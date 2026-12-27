package com.deliveriq.tenant;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TenantService {
    private final Map<String, TenantConfig> configs = new ConcurrentHashMap<>();

    public TenantService() {
        configs.put("default", TenantConfig.defaultConfig("default"));
    }

    public TenantConfig getOrDefault(String tenantId) {
        return configs.computeIfAbsent(tenantId, TenantConfig::defaultConfig);
    }

    public TenantConfig save(TenantConfig config) {
        configs.put(config.id(), config);
        return config;
    }
}
