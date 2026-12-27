package com.deliveriq.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "deliveriq")
public record AppProperties(
        boolean evalModeEnabled,
        String aiAgentUrl,
        String aiAgentInternalToken,
        Tms tms,
        Cors cors,
        double rtoAssumedCostInr
) {
    public record Tms(
            String baseUrl,
            String apiKey,
            int connectTimeoutMs,
            int readTimeoutMs,
            int rateLimitPerMin,
            int maxRetries
    ) {}

    public record Cors(List<String> allowedOrigins) {}
}
