package com.deliveriq.shipment;

import com.deliveriq.ndr.NdrReason;
import com.deliveriq.timeline.TimelineEvent;
import com.deliveriq.timeline.TimelineService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/shipments")
public class ShipmentController {
    private final ShipmentRepository repo;
    private final TimelineService timelineService;

    public ShipmentController(ShipmentRepository repo, TimelineService timelineService) {
        this.repo = repo;
        this.timelineService = timelineService;
    }

    @GetMapping
    public List<Shipment> list(
            @RequestParam(defaultValue = "default") String tenantId,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean humanReviewRequired
    ) {
        return repo.findAllByTenant(tenantId).stream()
                .filter(s -> reason == null || reason.isBlank() || s.getNdrReason().name().equalsIgnoreCase(reason))
                .filter(s -> status == null || status.isBlank() || s.getStatus().equalsIgnoreCase(status))
                .filter(s -> language == null || language.isBlank() || s.getLanguage().equalsIgnoreCase(language))
                .filter(s -> search == null || search.isBlank() || s.getAwb().toLowerCase().contains(search.toLowerCase()))
                .filter(s -> humanReviewRequired == null || s.isHumanReviewRequired() == humanReviewRequired)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(
            @PathVariable String id,
            @RequestParam(defaultValue = "default") String tenantId
    ) {
        Shipment s = repo.findByTenantAndId(tenantId, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found"));
        List<TimelineEvent> timeline = timelineService.getForShipment(tenantId, id);
        return Map.of("shipment", s, "timeline", timeline);
    }

    @PostMapping("/seed")
    public Map<String, Object> seed(@RequestParam(defaultValue = "default") String tenantId) {
        String[][] samples = {
                {"DLV100001", "CUSTOMER_UNAVAILABLE", "hi"},
                {"DLV100002", "WRONG_OR_INCOMPLETE_ADDRESS", "en"},
                {"DLV100003", "PAYMENT_ISSUE", "hinglish"},
                {"DLV100004", "CUSTOMER_REFUSED", "ta"}
        };
        int added = 0;
        for (String[] row : samples) {
            if (repo.findByTenantAndAwb(tenantId, row[0]).isEmpty()) {
                Shipment s = new Shipment("shp-" + row[0], tenantId, row[0], NdrReason.fromSourceCode(row[1]), row[1]);
                s.setLanguage(row[2]);
                repo.save(s);
                timelineService.record(tenantId, s.getId(), null, "NDR_DETECTED", "TMS", "sandbox",
                        "NDR event ingested: " + row[1]);
                added++;
            }
        }
        return Map.of("seeded", added);
    }
}
