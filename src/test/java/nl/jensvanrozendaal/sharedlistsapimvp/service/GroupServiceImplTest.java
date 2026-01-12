package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupRole;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.GroupMemberResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class GroupServiceImplTest {

    private GroupRepository groupRepository;
    private GroupMembershipRepository groupMembershipRepository;
    private UserRepository userRepository;
    private GroupServiceImpl service;

    @BeforeEach
    void setUp() {
        groupRepository = Mockito.mock(GroupRepository.class);
        groupMembershipRepository = Mockito.mock(GroupMembershipRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        service = new GroupServiceImpl(groupRepository, groupMembershipRepository, userRepository);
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


    @Test
    void getGroupMembers_returnsAllMembers_whenUserIsMember() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setUsername("owner");

        User member = new User();
        member.setId(UUID.randomUUID());
        member.setUsername("member");

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setUser(owner);
        ownerMembership.setGroup(group);
        ownerMembership.setRole(GroupRole.OWNER);

        GroupMembership memberMembership = new GroupMembership();
        memberMembership.setUser(member);
        memberMembership.setGroup(group);
        memberMembership.setRole(GroupRole.USER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(groupMembershipRepository.findByGroup(group)).thenReturn(List.of(ownerMembership, memberMembership));

        List<GroupMemberResponse> result = service.getGroupMembers(groupId, owner);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(GroupMemberResponse::username).containsExactlyInAnyOrder("owner", "member");
    }

    @Test
    void getGroupMembers_throws_whenUserNotMember() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User nonMember = new User();
        nonMember.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(nonMember, group)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.getGroupMembers(groupId, nonMember));
    }

    @Test
    void removeMember_ownerCanRemoveUser() {
        UUID groupId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);
        group.setUsers(new HashSet<>());

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User target = new User();
        target.setId(targetUserId);
        group.getUsers().add(target);

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setUser(owner);
        ownerMembership.setRole(GroupRole.OWNER);

        GroupMembership targetMembership = new GroupMembership();
        targetMembership.setUser(target);
        targetMembership.setRole(GroupRole.USER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(target));
        when(groupMembershipRepository.findByUserAndGroup(target, group)).thenReturn(Optional.of(targetMembership));

        service.removeMember(groupId, targetUserId, owner);

        verify(groupMembershipRepository).delete(targetMembership);
        verify(groupRepository).save(group);
    }

    @Test
    void removeMember_adminCannotRemoveAdmin() {
        UUID groupId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User admin1 = new User();
        admin1.setId(UUID.randomUUID());

        User admin2 = new User();
        admin2.setId(targetUserId);

        GroupMembership admin1Membership = new GroupMembership();
        admin1Membership.setUser(admin1);
        admin1Membership.setRole(GroupRole.ADMIN);

        GroupMembership admin2Membership = new GroupMembership();
        admin2Membership.setUser(admin2);
        admin2Membership.setRole(GroupRole.ADMIN);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(admin1, group)).thenReturn(Optional.of(admin1Membership));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(admin2));
        when(groupMembershipRepository.findByUserAndGroup(admin2, group)).thenReturn(Optional.of(admin2Membership));

        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, targetUserId, admin1));
    }

    @Test
    void removeMember_cannotRemoveOwner() {
        UUID groupId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User admin = new User();
        admin.setId(UUID.randomUUID());

        User owner = new User();
        owner.setId(ownerId);

        GroupMembership adminMembership = new GroupMembership();
        adminMembership.setUser(admin);
        adminMembership.setRole(GroupRole.ADMIN);

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setUser(owner);
        ownerMembership.setRole(GroupRole.OWNER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(admin, group)).thenReturn(Optional.of(adminMembership));
        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));

        assertThrows(IllegalArgumentException.class, () -> service.removeMember(groupId, ownerId, admin));
    }

    @Test
    void promoteToAdmin_onlyOwnerCanPromote() {
        UUID groupId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User target = new User();
        target.setId(targetUserId);

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setRole(GroupRole.OWNER);

        GroupMembership targetMembership = new GroupMembership();
        targetMembership.setUser(target);
        targetMembership.setRole(GroupRole.USER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(target));
        when(groupMembershipRepository.findByUserAndGroup(target, group)).thenReturn(Optional.of(targetMembership));

        service.promoteToAdmin(groupId, targetUserId, owner);

        assertThat(targetMembership.getRole()).isEqualTo(GroupRole.ADMIN);
        verify(groupMembershipRepository).save(targetMembership);
    }

    @Test
    void promoteToAdmin_adminCannotPromote() {
        UUID groupId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User admin = new User();
        admin.setId(UUID.randomUUID());

        GroupMembership adminMembership = new GroupMembership();
        adminMembership.setRole(GroupRole.ADMIN);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(admin, group)).thenReturn(Optional.of(adminMembership));

        assertThrows(IllegalArgumentException.class, () -> service.promoteToAdmin(groupId, targetUserId, admin));
    }

    @Test
    void leaveGroup_memberCanLeave() {
        UUID groupId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);
        group.setUsers(new HashSet<>());

        User member = new User();
        member.setId(UUID.randomUUID());
        group.getUsers().add(member);

        GroupMembership membership = new GroupMembership();
        membership.setUser(member);
        membership.setRole(GroupRole.USER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(member, group)).thenReturn(Optional.of(membership));

        service.leaveGroup(groupId, member);

        verify(groupMembershipRepository).delete(membership);
        verify(groupRepository).save(group);
    }

    @Test
    void leaveGroup_ownerCannotLeaveWithOtherMembers() {
        UUID groupId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User owner = new User();
        owner.setId(UUID.randomUUID());

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setUser(owner);
        ownerMembership.setRole(GroupRole.OWNER);

        GroupMembership otherMembership = new GroupMembership();
        otherMembership.setRole(GroupRole.USER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(groupMembershipRepository.findByGroup(group)).thenReturn(List.of(ownerMembership, otherMembership));

        assertThrows(IllegalArgumentException.class, () -> service.leaveGroup(groupId, owner));
    }

    @Test
    void leaveGroup_ownerCanLeaveWhenOnlyMember_deletesGroup() {
        UUID groupId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User owner = new User();
        owner.setId(UUID.randomUUID());

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setUser(owner);
        ownerMembership.setRole(GroupRole.OWNER);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(groupMembershipRepository.findByGroup(group)).thenReturn(List.of(ownerMembership));

        service.leaveGroup(groupId, owner);

        verify(groupMembershipRepository).delete(ownerMembership);
        verify(groupRepository).delete(group);
    }

    @Test
    void demoteToUser_ownerCanDemoteAdmin() {
        UUID groupId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        Group group = new Group();
        group.setId(groupId);

        User owner = new User();
        owner.setId(UUID.randomUUID());

        User admin = new User();
        admin.setId(targetUserId);

        GroupMembership ownerMembership = new GroupMembership();
        ownerMembership.setRole(GroupRole.OWNER);

        GroupMembership adminMembership = new GroupMembership();
        adminMembership.setUser(admin);
        adminMembership.setRole(GroupRole.ADMIN);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(owner, group)).thenReturn(Optional.of(ownerMembership));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(admin));
        when(groupMembershipRepository.findByUserAndGroup(admin, group)).thenReturn(Optional.of(adminMembership));

        service.demoteToUser(groupId, targetUserId, owner);

        assertThat(adminMembership.getRole()).isEqualTo(GroupRole.USER);
        verify(groupMembershipRepository).save(adminMembership);
    }
}
