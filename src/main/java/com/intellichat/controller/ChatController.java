
package com.intellichat.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.intellichat.service.ConversationService;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ConversationService conversationService;

    public ChatController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    // Create a new conversation or continue an existing one
    @PostMapping("/chat")
    public Map<String, Object> chat(
            @RequestBody Map<String, Object> request) {

        String message = (String) request.get("message");

        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Message cannot be empty"
            );
        }

        Long conversationId = null;

        Object id = request.get("conversationId");

        if (id != null) {
            try {
                conversationId = Long.valueOf(id.toString());
            } catch (NumberFormatException e) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid conversation ID"
                );
            }
        }

        return conversationService.sendMessage(
            conversationId, message
        );
    }

    // Retrieve all conversations
    @GetMapping("/conversations")
    public List<Map<String, Object>> getAllConversations() {

        return conversationService.getAllConversations();
    }

    // Retrieve a particular conversation
    @GetMapping("/conversations/{id}")
    public Map<String, Object> getConversation(
            @PathVariable Long id) {

        return conversationService.getConversation(id);
    }

    // Delete a conversation
    @DeleteMapping("/conversations/{id}")
    public Map<String, String> deleteConversation(
            @PathVariable Long id) {

        conversationService.deleteConversation(id);

        return Map.of(
            "message",
            "Conversation deleted successfully"
        );
    }
}
