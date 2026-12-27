package com.deliveriq.ndr;

public enum NdrReason {
    CUSTOMER_UNAVAILABLE,
    WRONG_OR_INCOMPLETE_ADDRESS,
    CUSTOMER_REFUSED,
    DID_NOT_ORDER,
    PAYMENT_ISSUE,
    UNKNOWN;

    public static NdrReason fromSourceCode(String code) {
        if (code == null || code.isBlank()) return UNKNOWN;
        String norm = code.trim().toUpperCase();
        if (norm.contains("UNAVAILABLE") || norm.contains("DOOR_LOCKED") || norm.contains("NO_ANSWER")) {
            return CUSTOMER_UNAVAILABLE;
        }
        if (norm.contains("ADDRESS") || norm.contains("PINCODE") || norm.contains("INCOMPLETE")) {
            return WRONG_OR_INCOMPLETE_ADDRESS;
        }
        if (norm.contains("DID_NOT_ORDER") || norm.contains("NOT_ORDERED") || norm.contains("FAKE")) {
            return DID_NOT_ORDER;
        }
        if (norm.contains("REFUS") || norm.contains("REJECT")) {
            return CUSTOMER_REFUSED;
        }
        if (norm.contains("PAYMENT") || norm.contains("COD") || norm.contains("CASH")) {
            return PAYMENT_ISSUE;
        }
        return UNKNOWN;
    }
}
