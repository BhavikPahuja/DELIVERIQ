package com.deliveriq.tenant;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {
    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @GetMapping("/{tenantId}/config")
    public TenantConfig getConfig(@PathVariable String tenantId) {
        return tenantService.getOrDefault(tenantId);
    }

    @PutMapping("/{tenantId}/config")
    public TenantConfig updateConfig(@PathVariable String tenantId, @RequestBody TenantConfig body) {
        return tenantService.save(new TenantConfig(
                tenantId,
                body.displayName(),
                body.tone(),
                body.enabledLanguages(),
                body.allowedActions(),
                body.quietHoursStart(),
                body.quietHoursEnd(),
                body.timezone(),
                body.reminderDelayMinutes()
        ));
    }
}
