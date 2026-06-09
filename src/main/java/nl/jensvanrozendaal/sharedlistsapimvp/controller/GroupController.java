package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.GroupMemberResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups")
@Validated
public class GroupController {

    private final GroupService groupService;
    private final UserRepository userRepository;

    public GroupController(GroupService groupService, UserRepository userRepository) {
        this.groupService = groupService;
        this.userRepository = userRepository;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    // 1. Maak een groep
    @PostMapping
    public ResponseEntity<Group> createGroup(@Valid @RequestBody CreateGroupRequest body) {
        Group group = groupService.createGroup(body.name(), currentUser());
        return ResponseEntity.ok(group);
    }

    // 2. Join een groep met code
    @PostMapping("/join")
    public ResponseEntity<Group> joinGroup(@Valid @RequestBody JoinGroupRequest body) {
        Group group = groupService.joinGroup(body.code(), currentUser());
        return ResponseEntity.ok(group);
    }

    // 3. Haal groepen van ingelogde user op
    @GetMapping
    public ResponseEntity<List<Group>> myGroups() {
        List<Group> groups = groupService.getGroupsForUser(currentUser());
        return ResponseEntity.ok(groups);
    }

    // 4. Haal alle leden van een groep op met hun rollen
    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<GroupMemberResponse>> getGroupMembers(@PathVariable UUID groupId) {
        List<GroupMemberResponse> members = groupService.getGroupMembers(groupId, currentUser());
        return ResponseEntity.ok(members);
    }

    // 5. Verwijder een lid uit de groep (alleen OWNER en ADMIN)
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID groupId,
            @PathVariable UUID userId) {
        groupService.removeMember(groupId, userId, currentUser());
        return ResponseEntity.noContent().build();
    }

    // 6. Promoveer een lid naar ADMIN (alleen OWNER)
    @PostMapping("/{groupId}/members/{userId}/promote")
    public ResponseEntity<Void> promoteToAdmin(
            @PathVariable UUID groupId,
            @PathVariable UUID userId) {
        groupService.promoteToAdmin(groupId, userId, currentUser());
        return ResponseEntity.noContent().build();
    }

    // 7. Degradeer een ADMIN naar USER (alleen OWNER)
    @PostMapping("/{groupId}/members/{userId}/demote")
    public ResponseEntity<Void> demoteToUser(
            @PathVariable UUID groupId,
            @PathVariable UUID userId) {
        groupService.demoteToUser(groupId, userId, currentUser());
        return ResponseEntity.noContent().build();
    }

    // 8. Verlaat een groep
    @PostMapping("/{groupId}/leave")
    public ResponseEntity<Void> leaveGroup(@PathVariable UUID groupId) {
        groupService.leaveGroup(groupId, currentUser());
        return ResponseEntity.noContent().build();
    }

    public record CreateGroupRequest(
            @NotBlank(message = "Group name is required")
            @Size(min = 3, max = 100, message = "Group name must be between 3 and 100 characters")
            String name
    ) {
    }

    public record JoinGroupRequest(
            @NotBlank(message = "Group code is required")
            @Size(min = 6, max = 10, message = "Group code must be between 6 and 10 characters")
            String code
    ) {
    }
}