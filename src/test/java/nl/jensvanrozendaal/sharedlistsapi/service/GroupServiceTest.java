package nl.jensvanrozendaal.sharedlistsapi.service;

import nl.jensvanrozendaal.sharedlistsapi.domain.Group;
import nl.jensvanrozendaal.sharedlistsapi.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapi.domain.MembershipRole;
import nl.jensvanrozendaal.sharedlistsapi.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapi.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(GroupService.class)
class GroupServiceTest {

    @Autowired GroupService groupService;
    @Autowired GroupRepository groupRepository;
    @Autowired UserRepository userRepository;
    @Autowired GroupMembershipRepository membershipRepository;

    @Test
    void adminCanCreateGroupAndBeMember() {
        Group g = groupService.createGroup("Family", "admin@example.com", "Admin");
        assertNotNull(g.getId());
        var memberships = membershipRepository.findAll();
        assertEquals(1, memberships.size());
        GroupMembership m = memberships.getFirst();
        assertEquals(MembershipRole.ADMIN, m.getRole());
    }

    @Test
    void onlyAdminCanAddMembers() {
        Group g = groupService.createGroup("Trip", "owner@example.com", "Owner");
        // Admin adds viewer
        var added = groupService.addMember(g.getId(), "owner@example.com", "viewer@example.com", "Viewer", MembershipRole.VIEWER);
        assertEquals(MembershipRole.VIEWER, added.getRole());

        // Non-admin cannot add
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
            groupService.addMember(g.getId(), "viewer@example.com", "ed@example.com", "Ed", MembershipRole.EDITOR)
        );
        assertTrue(ex.getMessage().contains("Only admins"));
    }
}
