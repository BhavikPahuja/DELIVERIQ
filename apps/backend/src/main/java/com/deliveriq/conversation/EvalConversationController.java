package com.deliveriq.conversation;

import com.deliveriq.config.AppProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Exact automated evaluator contract specified in Section 13 of DELIVERIQ_Antigravity_Build_Plan.md.
 * Paths and JSON field names must NOT be altered.
 */
@RestController
@RequestMapping("/api/eval/conversations")
public class EvalConversationController {

    public record StartEvalRequest(
            @NotBlank String awb,
            @JsonProperty("tms_api_key") @NotBlank String tmsApiKey
    ) {}

    public record EvalMessage(String text) {}

    public record StartEvalResponse(
            @JsonProperty("conversation_id") String conversationId,
            List<EvalMessage> messages
    ) {}

    public record CustomerEvalMessageRequest(@NotBlank String text) {}

    public record CustomerEvalMessageResponse(List<EvalMessage> messages) {}

    private final AppProperties props;
    private final ConversationService conversationService;

    public EvalConversationController(AppProperties props, ConversationService conversationService) {
        this.props = props;
        this.conversationService = conversationService;
    }

    private void ensureEvalMode() {
        if (!props.evalModeEnabled()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Evaluation mode is disabled");
        }
    }

    @PostMapping
    public StartEvalResponse startConversation(@Valid @RequestBody StartEvalRequest request) {
        ensureEvalMode();
        // Do NOT log or persist request.tmsApiKey()
        ConversationService.ConversationRecord record =
                conversationService.startOrGet("default", request.awb(), request.tmsApiKey());
        List<EvalMessage> msgs = record.messages.stream()
                .filter(m -> "AI".equals(m.sender()))
                .map(m -> new EvalMessage(m.text()))
                .toList();
        return new StartEvalResponse(record.id, msgs);
    }

    @PostMapping("/{id}/messages")
    public CustomerEvalMessageResponse postMessage(
            @PathVariable String id,
            @Valid @RequestBody CustomerEvalMessageRequest request
    ) {
        ensureEvalMode();
        List<String> replies = conversationService.handleCustomerMessage(id, request.text(), null);
        return new CustomerEvalMessageResponse(replies.stream().map(EvalMessage::new).toList());
    }
}
