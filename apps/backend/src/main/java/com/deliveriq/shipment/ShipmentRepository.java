package com.deliveriq.shipment;

import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ShipmentRepository {
    private final Map<String, Shipment> byId = new ConcurrentHashMap<>();

    public Shipment save(Shipment shipment) {
        byId.put(shipment.getId(), shipment);
        return shipment;
    }

    public Optional<Shipment> findByTenantAndId(String tenantId, String id) {
        Shipment s = byId.get(id);
        return (s != null && s.getTenantId().equals(tenantId)) ? Optional.of(s) : Optional.empty();
    }

    public Optional<Shipment> findByTenantAndAwb(String tenantId, String awb) {
        return byId.values().stream()
                .filter(s -> s.getTenantId().equals(tenantId) && s.getAwb().equalsIgnoreCase(awb))
                .findFirst();
    }

    public List<Shipment> findAllByTenant(String tenantId) {
        return byId.values().stream()
                .filter(s -> s.getTenantId().equals(tenantId))
                .sorted(Comparator.comparing(Shipment::getNdrEventAt).reversed())
                .toList();
    }
}
