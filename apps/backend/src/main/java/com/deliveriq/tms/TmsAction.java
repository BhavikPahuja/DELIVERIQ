package com.deliveriq.tms;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;

/** Durable logical action record for idempotent TMS write-back. */
public class TmsAction {
    private final String id;
    private final String tenantId;
    private final String shipmentId;
    private final String conversationId;
    private final String actionType;
    private final int outcomeVersion;
    private final String idempotencyKey;
    private final Map<String, Object> payload;
    private TmsActionState state = TmsActionState.PENDING;
    private int attempts = 0;
    private String lastError;
    private Instant updatedAt = Instant.now();

    public TmsAction(String tenantId, String shipmentId, String conversationId,
                     String actionType, int outcomeVersion, Map<String, Object> payload) {
        this.id = UUID.randomUUID().toString();
        this.tenantId = tenantId;
        this.shipmentId = shipmentId;
        this.conversationId = conversationId;
        this.actionType = actionType;
        this.outcomeVersion = outcomeVersion;
        this.payload = Map.copyOf(payload);
        this.idempotencyKey = computeIdempotencyKey(tenantId, shipmentId, conversationId, actionType, outcomeVersion);
    }

    public static String computeIdempotencyKey(String tenantId, String shipmentId,
                                               String conversationId, String actionType, int version) {
        String raw = String.join("|", tenantId, shipmentId, conversationId, actionType, String.valueOf(version));
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return "diq-" + HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8))).substring(0, 32);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public String getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getShipmentId() { return shipmentId; }
    public String getConversationId() { return conversationId; }
    public String getActionType() { return actionType; }
    public int getOutcomeVersion() { return outcomeVersion; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Map<String, Object> getPayload() { return payload; }
    public TmsActionState getState() { return state; }
    public int getAttempts() { return attempts; }
    public String getLastError() { return lastError; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void mark(TmsActionState newState, String error) {
        this.state = newState;
        this.lastError = error;
        this.updatedAt = Instant.now();
    }

    public void incrementAttempts() {
        this.attempts++;
        this.updatedAt = Instant.now();
    }
}
