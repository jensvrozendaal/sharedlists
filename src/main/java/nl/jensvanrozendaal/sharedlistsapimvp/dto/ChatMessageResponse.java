package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO for representing a chat message.
 */
public record ChatMessageResponse(
        UUID id,
        UUID groupId,
        UUID senderId,
        String senderUsername,
        String content,
        Instant sentAt
) {
}

