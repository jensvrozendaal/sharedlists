package nl.jensvanrozendaal.sharedlistsapi.service;

import nl.jensvanrozendaal.sharedlistsapi.domain.*;
import nl.jensvanrozendaal.sharedlistsapi.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapi.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final GroupMembershipRepository membershipRepository;

    public GroupService(GroupRepository groupRepository, UserRepository userRepository, GroupMembershipRepository membershipRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    @Transactional
    public Group createGroup(String name, String creatorEmail, String creatorDisplayName) {
        User creator = userRepository.findByEmail(creatorEmail)
                .orElseGet(() -> userRepository.save(new User(creatorEmail, creatorDisplayName)));
        Group group = groupRepository.save(new Group(name));
        membershipRepository.save(new GroupMembership(group, creator, MembershipRole.ADMIN));
        return group;
    }

    @Transactional
    public GroupMembership addMember(Long groupId, String requesterEmail, String memberEmail, String memberDisplayName, MembershipRole role) {
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        User requester = userRepository.findByEmail(requesterEmail).orElseThrow(() -> new IllegalArgumentException("Requester not found"));
        GroupMembership requesterMembership = membershipRepository.findByGroupAndUser(group, requester)
                .orElseThrow(() -> new IllegalStateException("Requester is not a member"));
        if (requesterMembership.getRole() != MembershipRole.ADMIN) {
            throw new IllegalStateException("Only admins can add members");
        }
        User member = userRepository.findByEmail(memberEmail)
                .orElseGet(() -> userRepository.save(new User(memberEmail, memberDisplayName)));
        return membershipRepository.save(new GroupMembership(group, member, role));
    }
}
