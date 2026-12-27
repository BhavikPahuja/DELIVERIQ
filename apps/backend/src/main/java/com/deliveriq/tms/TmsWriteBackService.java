package com.deliveriq.tms;

import com.deliveriq.timeline.TimelineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Durable write-back orchestrator implementing:
 * PENDING -> IN_PROGRESS -> CONFIRMED / FAILED / UNKNOWN -> RECONCILING -> CONFIRMED / MANUAL_REVIEW
 */
@Service
public class TmsWriteBackService {

    public interface Transport {
        TmsClient.TmsWriteResult write(TmsAction action, String awb, String apiKeyOverride);
        boolean isActionReflected(TmsAction action, String awb, String apiKeyOverride);
    }

    private final Map<String, TmsAction> actionsByIdempotencyKey = new ConcurrentHashMap<>();
    private final TimelineService timelineService;
    private final Transport transport;

    @Autowired
    public TmsWriteBackService(TmsClient tmsClient, TimelineService timelineService) {
        this.timelineService = timelineService;
        this.transport = new Transport() {
            @Override
            public TmsClient.TmsWriteResult write(TmsAction action, String awb, String apiKeyOverride) {
                return tmsClient.executeAction(action, awb, apiKeyOverride);
            }

            @Override
            public boolean isActionReflected(TmsAction action, String awb, String apiKeyOverride) {
                return tmsClient.verifyActionReflected(action, awb, apiKeyOverride);
            }
        };
    }

    public TmsWriteBackService(Transport transport, TimelineService timelineService) {
        this.transport = transport;
        this.timelineService = timelineService;
    }

    public TmsAction executeIdempotent(TmsAction candidate, String awb, String apiKeyOverride) {
        TmsAction action = actionsByIdempotencyKey.computeIfAbsent(candidate.getIdempotencyKey(), k -> candidate);
        if (action.getState() == TmsActionState.CONFIRMED) {
            return action;
        }

        action.mark(TmsActionState.IN_PROGRESS, null);
        action.incrementAttempts();
        timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                "TMS_ACTION_STARTED", "SYSTEM", "write-back",
                "Submitting " + action.getActionType() + " (key=" + action.getIdempotencyKey() + ")");

        TmsClient.TmsWriteResult res = transport.write(action, awb, apiKeyOverride);
        if (res.confirmed()) {
            action.mark(TmsActionState.CONFIRMED, null);
            timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                    "TMS_ACTION_CONFIRMED", "SYSTEM", "write-back",
                    "Confirmed " + action.getActionType() + " in TMS");
            return action;
        }

        if (res.ambiguousTimeout()) {
            action.mark(TmsActionState.UNKNOWN, res.error());
            timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                    "TMS_ACTION_UNKNOWN", "SYSTEM", "write-back",
                    "Lost response during " + action.getActionType() + "; entering reconciliation");
            return reconcile(action, awb, apiKeyOverride);
        }

        action.mark(TmsActionState.FAILED, res.error());
        timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                "TMS_ACTION_FAILED", "SYSTEM", "write-back",
                "Failed " + action.getActionType() + ": " + res.error());
        return action;
    }

    public TmsAction reconcile(TmsAction action, String awb, String apiKeyOverride) {
        action.mark(TmsActionState.RECONCILING, action.getLastError());
        boolean reflected = transport.isActionReflected(action, awb, apiKeyOverride);
        if (reflected) {
            action.mark(TmsActionState.CONFIRMED, null);
            timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                    "TMS_ACTION_RECONCILED_CONFIRMED", "SYSTEM", "reconciler",
                    "Verified " + action.getActionType() + " already applied in TMS without duplicate write");
        } else {
            action.mark(TmsActionState.MANUAL_REVIEW, "Could not verify TMS write outcome safely");
            timelineService.record(action.getTenantId(), action.getShipmentId(), action.getConversationId(),
                    "TMS_ACTION_MANUAL_REVIEW", "SYSTEM", "reconciler",
                    "Outcome ambiguous; escalated " + action.getActionType() + " for manual review");
        }
        return action;
    }
}
