package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupRole;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups")
public class GroupRoleController {

    private final GroupMembershipRepository groupMembershipRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public GroupRoleController(GroupMembershipRepository groupMembershipRepository,
                               GroupRepository groupRepository,
                               UserRepository userRepository) {
        this.groupMembershipRepository = groupMembershipRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/{groupId}/role")
    public GroupRole getUserRoleInGroup(@PathVariable UUID groupId, Authentication authentication) {
        String username = authentication.getName();
        var user = userRepository.findByUsername(username).orElse(null);
        var group = groupRepository.findById(groupId).orElse(null);
        if (user == null || group == null) return null;
        var membership = groupMembershipRepository.findByUserAndGroup(user, group).orElse(null);
        return membership != null ? membership.getRole() : null;
    }
}
