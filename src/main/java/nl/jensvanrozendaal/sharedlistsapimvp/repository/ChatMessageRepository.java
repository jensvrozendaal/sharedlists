package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.ChatMessage;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    /**
     * Find all messages for a group, ordered by sentAt descending (newest first).
     */
    List<ChatMessage> findByGroupOrderBySentAtDesc(Group group);

    /**
     * Find messages for a group with pagination.
     */
    Page<ChatMessage> findByGroupOrderBySentAtDesc(Group group, Pageable pageable);

    /**
     * Find messages sent after a certain time (for polling new messages).
     */
    List<ChatMessage> findByGroupAndSentAtAfterOrderBySentAtAsc(Group group, Instant after);

    /**
     * Count messages in a group.
     */
    long countByGroup(Group group);
}

