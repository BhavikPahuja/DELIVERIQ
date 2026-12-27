package com.deliveriq.shipment;

import com.deliveriq.ndr.NdrReason;

import java.time.Instant;

public class Shipment {
    private final String id;
    private final String tenantId;
    private final String awb;
    private String status;
    private NdrReason ndrReason;
    private String sourceReasonCode;
    private String language;
    private boolean humanReviewRequired;
    private String tmsActionState;
    private boolean confirmedDelivered;
    private Instant ndrEventAt;
    private Instant resolvedAt;

    public Shipment(String id, String tenantId, String awb, NdrReason ndrReason, String sourceReasonCode) {
        this.id = id;
        this.tenantId = tenantId;
        this.awb = awb;
        this.status = "NDR_OPEN";
        this.ndrReason = ndrReason;
        this.sourceReasonCode = sourceReasonCode;
        this.language = "en";
        this.tmsActionState = "NONE";
        this.ndrEventAt = Instant.now();
    }

    public String getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getAwb() { return awb; }
    public String getStatus() { return status; }
    public NdrReason getNdrReason() { return ndrReason; }
    public String getSourceReasonCode() { return sourceReasonCode; }
    public String getLanguage() { return language; }
    public boolean isHumanReviewRequired() { return humanReviewRequired; }
    public String getTmsActionState() { return tmsActionState; }
    public boolean isConfirmedDelivered() { return confirmedDelivered; }
    public Instant getNdrEventAt() { return ndrEventAt; }
    public Instant getResolvedAt() { return resolvedAt; }

    public void setStatus(String status) { this.status = status; }
    public void setLanguage(String language) { this.language = language; }
    public void setHumanReviewRequired(boolean humanReviewRequired) { this.humanReviewRequired = humanReviewRequired; }
    public void setTmsActionState(String tmsActionState) { this.tmsActionState = tmsActionState; }
    public void setConfirmedDelivered(boolean confirmedDelivered) { this.confirmedDelivered = confirmedDelivered; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
}
