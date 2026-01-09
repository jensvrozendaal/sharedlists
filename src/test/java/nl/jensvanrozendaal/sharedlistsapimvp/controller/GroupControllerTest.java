package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GroupControllerTest {

    GroupService groupService;
    UserRepository userRepository;
    GroupController controller;
    User currentUser;

    @BeforeEach
    void setUp() {
        groupService = Mockito.mock(GroupService.class);
        userRepository = Mockito.mock(UserRepository.class);
        controller = new GroupController(groupService, userRepository);

        currentUser = new User();
        currentUser.setId(UUID.randomUUID());
        currentUser.setUsername("testuser");

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken("testuser", null);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(currentUser));
    }

    @Test
    void createGroup_returns_created_group() {
        GroupController.CreateGroupRequest request = new GroupController.CreateGroupRequest("Test Group");
        Group group = new Group();
        group.setId(UUID.randomUUID());
        group.setName("Test Group");

        when(groupService.createGroup("Test Group", currentUser)).thenReturn(group);

        ResponseEntity<Group> response = controller.createGroup(request);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Test Group");
        verify(groupService).createGroup("Test Group", currentUser);
    }

    @Test
    void joinGroup_returns_joined_group() {
        GroupController.JoinGroupRequest request = new GroupController.JoinGroupRequest("ABC123");
        Group group = new Group();
        group.setId(UUID.randomUUID());
        group.setName("Existing Group");

        when(groupService.joinGroup("ABC123", currentUser)).thenReturn(group);

        ResponseEntity<Group> response = controller.joinGroup(request);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Existing Group");
        verify(groupService).joinGroup("ABC123", currentUser);
    }

    @Test
    void myGroups_returns_user_groups() {
        Group group1 = new Group();
        group1.setId(UUID.randomUUID());
        group1.setName("Group 1");

        Group group2 = new Group();
        group2.setId(UUID.randomUUID());
        group2.setName("Group 2");

        List<Group> groups = List.of(group1, group2);
        when(groupService.getGroupsForUser(currentUser)).thenReturn(groups);

        ResponseEntity<List<Group>> response = controller.myGroups();

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        verify(groupService).getGroupsForUser(currentUser);
    }
}
