package com.deliveriq.timeline;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Append-only business timeline per shipment. */
@Service
public class TimelineService {
    private final Map<String, List<TimelineEvent>> eventsByShipment = new ConcurrentHashMap<>();

    public TimelineEvent record(String tenantId, String shipmentId, String conversationId,
                                String eventType, String actorType, String actorId, String summary) {
        TimelineEvent event = TimelineEvent.create(tenantId, shipmentId, conversationId,
                eventType, actorType, actorId, summary);
        eventsByShipment.computeIfAbsent(shipmentId, k -> Collections.synchronizedList(new ArrayList<>())).add(event);
        return event;
    }

    public List<TimelineEvent> getForShipment(String tenantId, String shipmentId) {
        return eventsByShipment.getOrDefault(shipmentId, List.of()).stream()
                .filter(e -> e.tenantId().equals(tenantId))
                .toList();
    }
}
