package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import jakarta.validation.Valid;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // (optioneel) 3. Haal groepen van ingelogde user op
    @GetMapping
    public ResponseEntity<List<Group>> myGroups() {
        List<Group> groups = groupService.getGroupsForUser(currentUser());
        return ResponseEntity.ok(groups);
    }

    public record CreateGroupRequest(String name) {
    }

    public record JoinGroupRequest(String code) {
    }
}