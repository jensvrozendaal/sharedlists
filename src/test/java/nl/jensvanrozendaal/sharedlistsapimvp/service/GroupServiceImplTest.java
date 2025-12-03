package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class GroupServiceImplTest {

    private GroupRepository groupRepository;
    private GroupMembershipRepository groupMembershipRepository;
    private GroupServiceImpl service;

    @BeforeEach
    void setUp() {
        groupRepository = Mockito.mock(GroupRepository.class);
        groupMembershipRepository = Mockito.mock(GroupMembershipRepository.class);
        service = new GroupServiceImpl(groupRepository, groupMembershipRepository);
    }

    @Test
    void createGroup_generatesJoinCode_addsOwner_andSaves() {
        User owner = new User(null, "alice", "pw", "ROLE_USER");
        when(groupRepository.existsByJoinCode(anyString())).thenReturn(false);
        ArgumentCaptor<Group> captor = ArgumentCaptor.forClass(Group.class);

        when(groupRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Group result = service.createGroup("My Group", owner);

        verify(groupRepository).save(captor.capture());
        Group toSave = captor.getValue();
        assertThat(toSave.getName()).isEqualTo("My Group");
        assertThat(toSave.getUsers()).contains(owner);
        assertThat(toSave.getJoinCode()).isNotBlank();
        assertThat(result.getJoinCode()).isEqualTo(toSave.getJoinCode());
    }

    @Test
    void joinGroup_happyPath_addsUser() {
        Group g = new Group();
        g.setUsers(new java.util.HashSet<>());
        when(groupRepository.findByJoinCode("CODE")).thenReturn(Optional.of(g));
        // ensure save returns the group to avoid null
        when(groupRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        User user = new User(null, "bob", "pw", "ROLE_USER");

        Group res = service.joinGroup("CODE", user);
        assertThat(res.getUsers()).contains(user);
    }

    @Test
    void joinGroup_notFound_throws() {
        User user = new User();

        when(groupRepository.findByJoinCode("NOPE")).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.joinGroup("NOPE", user)
        );
    }


    @Test
    void getGroupsForUser_filtersByMembership() {
        User u = new User(null, "alice", "pw", "ROLE_USER");
        Group g1 = new Group();
        g1.setUsers(new java.util.HashSet<>(List.of(u)));
        Group g2 = new Group();
        g2.setUsers(new java.util.HashSet<>());
        when(groupRepository.findAll()).thenReturn(List.of(g1, g2));

        List<Group> groups = service.getGroupsForUser(u);
        assertThat(groups).containsExactly(g1);
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();

        when(groupRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getById(id)
        );
    }
}
