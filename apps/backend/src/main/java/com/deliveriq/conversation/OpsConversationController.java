package com.deliveriq.conversation;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/conversations")
public class OpsConversationController {
    private final ConversationService conversationService;

    public OpsConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        ConversationService.ConversationRecord r = conversationService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
        return Map.of(
                "id", r.id,
                "awb", r.awb,
                "owner", r.owner,
                "status", r.status,
                "optedOut", r.optedOut,
                "messages", r.messages
        );
    }

    @PostMapping("/{id}/takeover")
    public Map<String, Object> takeOver(
            @PathVariable String id,
            @RequestParam(defaultValue = "ops-user") String operatorId
    ) {
        ConversationService.ConversationRecord r = conversationService.takeOver(id, operatorId);
        return Map.of("id", r.id, "owner", r.owner, "status", "TAKEOVER_ACTIVE");
    }

    @PostMapping("/{id}/release")
    public Map<String, Object> release(
            @PathVariable String id,
            @RequestParam(defaultValue = "ops-user") String operatorId
    ) {
        ConversationService.ConversationRecord r = conversationService.returnToAi(id, operatorId);
        return Map.of("id", r.id, "owner", r.owner, "status", "AI_ACTIVE");
    }
}
