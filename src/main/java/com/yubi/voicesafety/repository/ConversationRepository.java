
package com.yubi.voicesafety.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.yubi.voicesafety.entity.Conversation;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {
}
