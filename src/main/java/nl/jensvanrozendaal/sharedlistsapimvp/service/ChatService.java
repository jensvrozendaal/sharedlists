package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.ChatMessageResponse;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ChatService {

    /**
     * Send a message to a group.
     * User must be a member of the group.
     */
    ChatMessageResponse sendMessage(UUID groupId, String content, User sender);

    /**
     * Get all messages for a group (newest first).
     * User must be a member of the group.
     */
    List<ChatMessageResponse> getMessages(UUID groupId, User user);

    /**
     * Get messages for a group with pagination.
     * User must be a member of the group.
     */
    Page<ChatMessageResponse> getMessages(UUID groupId, User user, int page, int size);

    /**
     * Get new messages since a certain timestamp (for polling).
     * User must be a member of the group.
     */
    List<ChatMessageResponse> getMessagesSince(UUID groupId, Instant since, User user);
}

