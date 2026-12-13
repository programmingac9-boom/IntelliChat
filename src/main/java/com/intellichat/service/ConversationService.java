
package com.intellichat.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.intellichat.model.Conversation;
import com.intellichat.repository.ConversationRepository;

@Service
public class ConversationService {

    private final ConversationRepository repository;
    private final AIService aiService;

    public ConversationService(
            ConversationRepository repository,
            AIService aiService) {

        this.repository = repository;
        this.aiService = aiService;
    }

    // Create conversation and save messages
    @Transactional
    public Map<String, Object> sendMessage(
            Long conversationId,
            String message) {

        if (message == null || message.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Message cannot be empty"
            );
        }

        Conversation conversation;

        if (conversationId == null) {

            conversation = new Conversation(
                createTitle(message)
            );

        } else {

            conversation = repository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found"
                ));
        }

        // Save user message in the conversation
        conversation.addMessage("user", message);

        // Generate AI response
        String reply = aiService.generateResponse(message);

        // Save AI response
        conversation.addMessage("assistant", reply);

        Conversation saved = repository.save(conversation);

        return Map.of(
            "conversationId", saved.getId(),
            "title", saved.getTitle(),
            "reply", reply
        );
    }

    // Generate conversation title
    private String createTitle(String message) {

        String title = message.strip()
            .replaceAll("\\s+", " ");

        if (title.length() > 60) {
            return title.substring(0, 57) + "...";
        }

        return title;
    }

    // Get all conversations
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllConversations() {

        return repository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(conversation -> Map.<String, Object>of(
                "id", conversation.getId(),
                "title", conversation.getTitle(),
                "createdAt", conversation.getCreatedAt()
            ))
            .toList();
    }

    // Get conversation and its messages
    @Transactional(readOnly = true)
    public Map<String, Object> getConversation(Long id) {

        Conversation conversation = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Conversation not found"
            ));

        List<Map<String, Object>> history =
            conversation.getMessages().stream()
                .map(message -> Map.<String, Object>of(
                    "role", message.getRole(),
                    "content", message.getContent(),
                    "createdAt", message.getCreatedAt()
                ))
                .toList();

        return Map.of(
            "id", conversation.getId(),
            "title", conversation.getTitle(),
            "messages", history
        );
    }

    // Delete conversation
    @Transactional
    public void deleteConversation(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Conversation not found"
            );
        }

        repository.deleteById(id);
    }
}