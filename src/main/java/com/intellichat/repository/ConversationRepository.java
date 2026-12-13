
package com.intellichat.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.intellichat.model.Conversation;

@Repository
public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findAllByOrderByCreatedAtDesc();

}
