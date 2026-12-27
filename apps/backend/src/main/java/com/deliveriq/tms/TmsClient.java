package com.deliveriq.tms;

import com.deliveriq.common.LogRedactor;
import com.deliveriq.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Resilient client for the Dellivery mock TMS sandbox.
 * Concrete endpoint paths can be adjusted once the live sandbox OpenAPI docs are inspected.
 */
@Component
public class TmsClient {
    private static final Logger log = LoggerFactory.getLogger(TmsClient.class);

    private final AppProperties props;
    private final TmsRateLimiter rateLimiter;
    private final RestClient restClient;

    public TmsClient(AppProperties props, TmsRateLimiter rateLimiter) {
        this.props = props;
        this.rateLimiter = rateLimiter;
        this.restClient = RestClient.builder()
                .baseUrl(props.tms().baseUrl())
                .build();
    }

    public record TmsWriteResult(boolean confirmed, boolean ambiguousTimeout, String error) {}

    public Optional<Map<String, Object>> fetchShipmentByAwb(String awb, String apiKeyOverride) {
        String key = resolveKey(apiKeyOverride);
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        if (!rateLimiter.tryAcquire()) {
            throw new IllegalStateException("TMS rate limit reached (30 req/min). Retry later.");
        }
        String correlationId = UUID.randomUUID().toString();
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = restClient.get()
                    .uri("/v1/shipments/{awb}", awb)
                    .header("X-API-Key", key)
                    .header("X-Correlation-ID", correlationId)
                    .retrieve()
                    .body(Map.class);
            return Optional.ofNullable(body);
        } catch (Exception ex) {
            log.warn("TMS lookup failed correlationId={} awb={} err={}",
                    correlationId, awb, LogRedactor.redact(ex.getMessage()));
            return Optional.empty();
        }
    }

    public TmsWriteResult executeAction(TmsAction action, String awb, String apiKeyOverride) {
        String key = resolveKey(apiKeyOverride);
        if (key == null || key.isBlank()) {
            return new TmsWriteResult(false, false, "Missing TMS API key");
        }
        if (!rateLimiter.tryAcquire()) {
            return new TmsWriteResult(false, true, "Rate limit exceeded prior to write");
        }
        String correlationId = UUID.randomUUID().toString();
        try {
            restClient.post()
                    .uri("/v1/shipments/{awb}/actions", awb)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-API-Key", key)
                    .header("Idempotency-Key", action.getIdempotencyKey())
                    .header("X-Correlation-ID", correlationId)
                    .body(Map.of(
                            "action_type", action.getActionType(),
                            "payload", action.getPayload()
                    ))
                    .retrieve()
                    .toBodilessEntity();
            return new TmsWriteResult(true, false, null);
        } catch (org.springframework.web.client.ResourceAccessException ex) {
            // Network timeout / dropped response after write may have succeeded -> UNKNOWN
            log.warn("Ambiguous TMS write correlationId={} key={} err={}",
                    correlationId, action.getIdempotencyKey(), LogRedactor.redact(ex.getMessage()));
            return new TmsWriteResult(false, true, "Timeout or dropped response");
        } catch (Exception ex) {
            log.error("TMS write failed correlationId={} key={} err={}",
                    correlationId, action.getIdempotencyKey(), LogRedactor.redact(ex.getMessage()));
            return new TmsWriteResult(false, false, LogRedactor.redact(ex.getMessage()));
        }
    }

    public boolean verifyActionReflected(TmsAction action, String awb, String apiKeyOverride) {
        Optional<Map<String, Object>> shipment = fetchShipmentByAwb(awb, apiKeyOverride);
        if (shipment.isEmpty()) return false;
        Object applied = shipment.get().get("applied_idempotency_keys");
        if (applied instanceof List<?> list) {
            return list.contains(action.getIdempotencyKey());
        }
        Object lastAction = shipment.get().get("last_action_type");
        return action.getActionType().equals(String.valueOf(lastAction));
    }

    private String resolveKey(String override) {
        return (override != null && !override.isBlank()) ? override : props.tms().apiKey();
    }
}
