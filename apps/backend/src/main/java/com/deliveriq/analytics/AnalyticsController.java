package com.deliveriq.analytics;

import com.deliveriq.config.AppProperties;
import com.deliveriq.shipment.Shipment;
import com.deliveriq.shipment.ShipmentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {
    private final ShipmentRepository shipments;
    private final AppProperties props;

    public AnalyticsController(ShipmentRepository shipments, AppProperties props) {
        this.shipments = shipments;
        this.props = props;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary(@RequestParam(defaultValue = "default") String tenantId) {
        List<Shipment> all = shipments.findAllByTenant(tenantId);
        long total = all.size();
        long resolved = all.stream().filter(s -> s.getStatus().startsWith("RESOLVED") || s.getStatus().startsWith("CLOSED")).count();
        long confirmedRescues = all.stream().filter(Shipment::isConfirmedDelivered).count();
        long recoveryActions = all.stream().filter(s -> "CONFIRMED".equals(s.getTmsActionState())).count();
        long humanQueue = all.stream().filter(Shipment::isHumanReviewRequired).count();
        long tmsFailures = all.stream().filter(s -> "FAILED".equals(s.getTmsActionState()) || "MANUAL_REVIEW".equals(s.getTmsActionState())).count();
        double assumedRtoCost = props.rtoAssumedCostInr();

        return Map.of(
                "tenantId", tenantId,
                "totalEligibleNdrShipments", total,
                "resolvedConversations", resolved,
                "recoveryActionsVerified", recoveryActions,
                "confirmedRescues", confirmedRescues,
                "humanReviewQueue", humanQueue,
                "tmsWriteFailuresOrUnknown", tmsFailures,
                "recoveryActionRate", total == 0 ? 0.0 : (double) recoveryActions / total,
                "confirmedRescueRate", total == 0 ? 0.0 : (double) confirmedRescues / total,
                "assumedRtoCostInr", assumedRtoCost,
                "estimatedRtoCostAvoidedInr", confirmedRescues * assumedRtoCost
        );
    }
}
