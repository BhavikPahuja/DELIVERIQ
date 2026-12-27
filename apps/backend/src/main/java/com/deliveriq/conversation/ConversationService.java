package com.deliveriq.conversation;

import com.deliveriq.ndr.NdrReason;
import com.deliveriq.outcome.OutcomeType;
import com.deliveriq.policy.PolicyValidationService;
import com.deliveriq.reminder.ReminderService;
import com.deliveriq.shipment.Shipment;
import com.deliveriq.shipment.ShipmentRepository;
import com.deliveriq.tenant.TenantConfig;
import com.deliveriq.tenant.TenantService;
import com.deliveriq.timeline.TimelineService;
import com.deliveriq.tms.TmsAction;
import com.deliveriq.tms.TmsActionState;
import com.deliveriq.tms.TmsClient;
import com.deliveriq.tms.TmsWriteBackService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ConversationService {

    public record MessageEntry(String id, String sender, String text, Instant createdAt) {}

    public static class ConversationRecord {
        public final String id;
        public final String tenantId;
        public final String shipmentId;
        public final String awb;
        public Map<String, Object> agentState;
        public String owner = "AI";
        public String status = "OPEN";
        public boolean optedOut = false;
        public final List<MessageEntry> messages = Collections.synchronizedList(new ArrayList<>());

        public ConversationRecord(String id, String tenantId, String shipmentId, String awb, Map<String, Object> agentState) {
            this.id = id;
            this.tenantId = tenantId;
            this.shipmentId = shipmentId;
            this.awb = awb;
            this.agentState = new HashMap<>(agentState);
        }
    }

    private final Map<String, ConversationRecord> conversations = new ConcurrentHashMap<>();
    private final Map<String, String> convByTenantAndAwb = new ConcurrentHashMap<>();

    private final ShipmentRepository shipments;
    private final TenantService tenantService;
    private final TmsClient tmsClient;
    private final TmsWriteBackService writeBackService;
    private final PolicyValidationService policyService;
    private final ReminderService reminderService;
    private final TimelineService timelineService;
    private final AiAgentClient aiAgentClient;

    public ConversationService(
            ShipmentRepository shipments,
            TenantService tenantService,
            TmsClient tmsClient,
            TmsWriteBackService writeBackService,
            PolicyValidationService policyService,
            ReminderService reminderService,
            TimelineService timelineService,
            AiAgentClient aiAgentClient
    ) {
        this.shipments = shipments;
        this.tenantService = tenantService;
        this.tmsClient = tmsClient;
        this.writeBackService = writeBackService;
        this.policyService = policyService;
        this.reminderService = reminderService;
        this.timelineService = timelineService;
        this.aiAgentClient = aiAgentClient;
    }

    public ConversationRecord startOrGet(String tenantId, String awb, String tmsApiKeyOverride) {
        String key = tenantId + "::" + awb.toUpperCase();
        String existingId = convByTenantAndAwb.get(key);
        if (existingId != null && conversations.containsKey(existingId)) {
            return conversations.get(existingId);
        }

        // Fetch NDR reason from TMS sandbox when reachable; never log or persist tmsApiKeyOverride
        NdrReason reason = NdrReason.CUSTOMER_UNAVAILABLE;
        String sourceReasonCode = "CUSTOMER_UNAVAILABLE";
        Optional<Map<String, Object>> tmsData = tmsClient.fetchShipmentByAwb(awb, tmsApiKeyOverride);
        if (tmsData.isPresent()) {
            Object raw = tmsData.get().get("ndr_reason");
            if (raw != null) {
                sourceReasonCode = String.valueOf(raw);
                reason = NdrReason.fromSourceCode(sourceReasonCode);
            }
        }

        String finalCode = sourceReasonCode;
        NdrReason finalReason = reason;
        Shipment shipment = shipments.findByTenantAndAwb(tenantId, awb)
                .orElseGet(() -> shipments.save(new Shipment("shp-" + awb, tenantId, awb, finalReason, finalCode)));

        TenantConfig brand = tenantService.getOrDefault(tenantId);
        String convId = "conv-" + UUID.randomUUID().toString().substring(0, 12);

        Map<String, Object> initialState = new HashMap<>();
        initialState.put("conversation_id", convId);
        initialState.put("tenant_id", tenantId);
        initialState.put("awb", awb);
        initialState.put("ndr_reason", shipment.getNdrReason().name());
        initialState.put("source_reason_code", shipment.getSourceReasonCode());
        initialState.put("current_workflow", "INITIAL");
        initialState.put("current_language", "en");
        initialState.put("owner", "AI");
        initialState.put("status", "OPEN");
        initialState.put("opted_out", false);
        initialState.put("allowed_actions", brand.allowedActions());
        initialState.put("enabled_languages", brand.enabledLanguages());
        initialState.put("brand_display_name", brand.displayName());

        Map<String, Object> resp = aiAgentClient.start(initialState);
        @SuppressWarnings("unchecked")
        Map<String, Object> updatedState = (Map<String, Object>) resp.getOrDefault("state", initialState);
        @SuppressWarnings("unchecked")
        List<String> replies = (List<String>) resp.getOrDefault("reply_messages", List.of());

        ConversationRecord record = new ConversationRecord(convId, tenantId, shipment.getId(), awb, updatedState);
        for (String text : replies) {
            record.messages.add(new MessageEntry(UUID.randomUUID().toString(), "AI", text, Instant.now()));
        }
        conversations.put(convId, record);
        convByTenantAndAwb.put(key, convId);

        reminderService.scheduleOnce(tenantId, convId, Instant.now().plusSeconds(brand.reminderDelayMinutes() * 60L));
        timelineService.record(tenantId, shipment.getId(), convId, "CONVERSATION_STARTED", "AI", "agent",
                "Started NDR workflow for " + shipment.getNdrReason());
        return record;
    }

    public List<String> handleCustomerMessage(String conversationId, String text, String tmsApiKeyOverride) {
        ConversationRecord record = conversations.get(conversationId);
        if (record == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found");
        }
        reminderService.cancel(conversationId);

        String inboundId = UUID.randomUUID().toString();
        record.messages.add(new MessageEntry(inboundId, "CUSTOMER", text, Instant.now()));

        if ("HUMAN".equals(record.owner)) {
            timelineService.record(record.tenantId, record.shipmentId, record.id,
                    "CUSTOMER_MESSAGE_DURING_TAKEOVER", "CUSTOMER", "consignee",
                    "Message queued for human operator");
            return List.of();
        }

        Map<String, Object> resp = aiAgentClient.sendMessage(record.agentState, inboundId, text);
        @SuppressWarnings("unchecked")
        Map<String, Object> newState = (Map<String, Object>) resp.getOrDefault("state", record.agentState);
        record.agentState = new HashMap<>(newState);
        record.optedOut = Boolean.TRUE.equals(newState.get("opted_out"));
        record.status = String.valueOf(newState.getOrDefault("status", record.status));

        @SuppressWarnings("unchecked")
        List<String> replies = new ArrayList<>((List<String>) resp.getOrDefault("reply_messages", List.of()));
        Object proposalObj = resp.get("proposal");
        if (proposalObj instanceof Map<?, ?> proposalMap) {
            String outcomeName = String.valueOf(proposalMap.get("outcome_type"));
            @SuppressWarnings("unchecked")
            Map<String, Object> payload = (Map<String, Object>) proposalMap.get("payload");
            TenantConfig brand = tenantService.getOrDefault(record.tenantId);

            OutcomeType outcomeType = OutcomeType.valueOf(outcomeName);
            PolicyValidationService.ValidationResult vr = policyService.validateProposal(
                    outcomeType, payload != null ? payload : Map.of(),
                    brand.allowedActions(), record.optedOut, "HUMAN".equals(record.owner));

            if (vr.allowed()) {
                TmsAction action = new TmsAction(
                        record.tenantId, record.shipmentId, record.id,
                        outcomeType.name(), 1, payload != null ? payload : Map.of()
                );
                TmsAction result = writeBackService.executeIdempotent(action, record.awb, tmsApiKeyOverride);
                shipments.findByTenantAndId(record.tenantId, record.shipmentId).ifPresent(s -> {
                    s.setTmsActionState(result.getState().name());
                    if (result.getState() == TmsActionState.CONFIRMED) {
                        s.setStatus("RESOLVED_" + outcomeType.name());
                        s.setResolvedAt(Instant.now());
                        replies.clear();
                        replies.add("Confirmed: your " + outcomeType.name() + " request for shipment "
                                + record.awb + " has been verified in our delivery system.");
                    } else {
                        s.setHumanReviewRequired(true);
                        replies.clear();
                        replies.add("We received your request for shipment " + record.awb
                                + " and our operations team is verifying it before confirming.");
                    }
                });
            } else {
                timelineService.record(record.tenantId, record.shipmentId, record.id,
                        "POLICY_REJECTED", "SYSTEM", "policy-engine", vr.reason());
                replies.clear();
                replies.add("I couldn't apply that action automatically (" + vr.reason()
                        + "). Connecting you to our operations team.");
            }
        }

        for (String r : replies) {
            record.messages.add(new MessageEntry(UUID.randomUUID().toString(), "AI", r, Instant.now()));
        }
        return replies;
    }

    public synchronized ConversationRecord takeOver(String conversationId, String operatorId) {
        ConversationRecord record = conversations.get(conversationId);
        if (record == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found");
        }
        record.owner = "HUMAN";
        record.agentState.put("owner", "HUMAN");
        reminderService.cancel(conversationId);
        shipments.findByTenantAndId(record.tenantId, record.shipmentId)
                .ifPresent(s -> s.setHumanReviewRequired(true));
        timelineService.record(record.tenantId, record.shipmentId, record.id,
                "HUMAN_TAKEOVER", "HUMAN", operatorId, "Operator took over conversation");
        return record;
    }

    public synchronized ConversationRecord returnToAi(String conversationId, String operatorId) {
        ConversationRecord record = conversations.get(conversationId);
        if (record == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found");
        }
        record.owner = "AI";
        record.agentState.put("owner", "AI");
        timelineService.record(record.tenantId, record.shipmentId, record.id,
                "RETURNED_TO_AI", "HUMAN", operatorId, "Operator returned conversation to AI");
        return record;
    }

    public Optional<ConversationRecord> getById(String id) {
        return Optional.ofNullable(conversations.get(id));
    }
}
