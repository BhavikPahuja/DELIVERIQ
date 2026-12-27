package com.deliveriq.conversation;

import com.deliveriq.config.AppProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class AiAgentClient {
    private final RestClient restClient;
    private final String internalToken;

    public AiAgentClient(AppProperties props) {
        this.internalToken = props.aiAgentInternalToken();
        this.restClient = RestClient.builder()
                .baseUrl(props.aiAgentUrl())
                .build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> start(Map<String, Object> state) {
        return restClient.post()
                .uri("/v1/agent/start")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Internal-Token", internalToken == null ? "" : internalToken)
                .body(Map.of("state", state))
                .retrieve()
                .body(Map.class);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> sendMessage(Map<String, Object> state, String messageId, String text) {
        return restClient.post()
                .uri("/v1/agent/message")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Internal-Token", internalToken == null ? "" : internalToken)
                .body(Map.of("state", state, "message_id", messageId, "text", text))
                .retrieve()
                .body(Map.class);
    }
}
