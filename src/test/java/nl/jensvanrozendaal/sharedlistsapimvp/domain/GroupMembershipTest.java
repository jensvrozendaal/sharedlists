package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GroupMembershipTest {

    @Test
    void groupMembership_shouldBeCreatedWithProperties() {
        // Arrange
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        Group group = new Group();
        group.setId(UUID.randomUUID());
        group.setName("Test Group");

        // Act
        GroupMembership membership = new GroupMembership();
        membership.setId(id);
        membership.setUser(user);
        membership.setGroup(group);
        membership.setRole(GroupRole.USER);

        // Assert
        assertThat(membership.getId()).isEqualTo(id);
        assertThat(membership.getUser()).isEqualTo(user);
        assertThat(membership.getGroup()).isEqualTo(group);
        assertThat(membership.getRole()).isEqualTo(GroupRole.USER);
    }

    @Test
    void groupMembership_shouldSupportAdminRole() {
        // Arrange
        GroupMembership membership = new GroupMembership();

        // Act
        membership.setRole(GroupRole.ADMIN);

        // Assert
        assertThat(membership.getRole()).isEqualTo(GroupRole.ADMIN);
    }

    @Test
    void groupMembership_shouldSupportOwnerRole() {
        // Arrange
        GroupMembership membership = new GroupMembership();

        // Act
        membership.setRole(GroupRole.OWNER);

        // Assert
        assertThat(membership.getRole()).isEqualTo(GroupRole.OWNER);
    }

    @Test
    void groupMembership_shouldSupportUserRole() {
        // Arrange
        GroupMembership membership = new GroupMembership();

        // Act
        membership.setRole(GroupRole.USER);

        // Assert
        assertThat(membership.getRole()).isEqualTo(GroupRole.USER);
    }

    @Test
    void groupRole_shouldHaveThreeValues() {
        // Assert
        GroupRole[] roles = GroupRole.values();
        assertThat(roles).hasSize(3).contains(GroupRole.OWNER, GroupRole.ADMIN, GroupRole.USER);
    }
}
