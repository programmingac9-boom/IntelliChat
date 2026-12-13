
package com.intellichat.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "conversations")
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(
        mappedBy = "conversation",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("createdAt ASC")
    private List<ChatMessage> messages = new ArrayList<>();

    protected Conversation() {
    }

    public Conversation(String title) {
        this.title = title;
        this.createdAt = LocalDateTime.now();
    }

    public void addMessage(String role, String content) {
        messages.add(new ChatMessage(this, role, content));
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }
}
