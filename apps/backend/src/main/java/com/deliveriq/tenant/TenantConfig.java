package com.deliveriq.tenant;

import java.util.List;

public record TenantConfig(
        String id,
        String displayName,
        String tone,
        List<String> enabledLanguages,
        List<String> allowedActions,
        String quietHoursStart,
        String quietHoursEnd,
        String timezone,
        int reminderDelayMinutes
) {
    public static TenantConfig defaultConfig(String id) {
        return new TenantConfig(
                id,
                "Dellivery Demo Brand",
                "helpful_concise",
                List.of("en", "hi", "hinglish", "ta"),
                List.of("REATTEMPT", "ADDRESS_CORRECTION", "PREPAID_REQUEST", "RTO_REQUEST"),
                "21:00",
                "09:00",
                "Asia/Kolkata",
                180
        );
    }
}
