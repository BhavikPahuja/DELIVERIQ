package com.deliveriq.timeline;

import java.time.Instant;
import java.util.UUID;

public record TimelineEvent(
        String id,
        String tenantId,
        String shipmentId,
        String conversationId,
        String eventType,
        String actorType,
        String actorId,
        String summary,
        Instant createdAt
) {
    public static TimelineEvent create(String tenantId, String shipmentId, String conversationId,
                                       String eventType, String actorType, String actorId, String summary) {
        return new TimelineEvent(
                UUID.randomUUID().toString(),
                tenantId, shipmentId, conversationId,
                eventType, actorType, actorId, summary, Instant.now()
        );
    }
}
