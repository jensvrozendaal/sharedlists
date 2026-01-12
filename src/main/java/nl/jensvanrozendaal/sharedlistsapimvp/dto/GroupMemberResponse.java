package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupRole;

import java.util.UUID;

/**
 * DTO for representing a group member with their role.
 */
public record GroupMemberResponse(
        UUID userId,
        String username,
        GroupRole role
) {
}

