package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.GroupMemberResponse;

import java.util.List;
import java.util.UUID;

public interface GroupService {

    Group createGroup(String name, User owner);

    Group joinGroup(String joinCode, User user);

    List<Group> getGroupsForUser(User user);

    Group getById(UUID id);

    /**
     * Get all members of a group with their roles.
     * User must be a member of the group to access this.
     */
    List<GroupMemberResponse> getGroupMembers(UUID groupId, User requestingUser);

    /**
     * Remove a member from a group.
     * Only OWNER and ADMIN can remove members.
     * ADMIN cannot remove OWNER or other ADMINs.
     * OWNER can remove anyone except themselves.
     */
    void removeMember(UUID groupId, UUID targetUserId, User requestingUser);

    /**
     * Promote a member to ADMIN role.
     * Only OWNER can promote members to ADMIN.
     */
    void promoteToAdmin(UUID groupId, UUID targetUserId, User requestingUser);

    /**
     * Demote an ADMIN back to USER role.
     * Only OWNER can demote ADMINs.
     */
    void demoteToUser(UUID groupId, UUID targetUserId, User requestingUser);

    /**
     * Leave a group voluntarily.
     * OWNER cannot leave unless they are the only member or transfer ownership first.
     */
    void leaveGroup(UUID groupId, User user);
}