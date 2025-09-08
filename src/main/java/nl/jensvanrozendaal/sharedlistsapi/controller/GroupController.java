package nl.jensvanrozendaal.sharedlistsapi.controller;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import nl.jensvanrozendaal.sharedlistsapi.domain.Group;
import nl.jensvanrozendaal.sharedlistsapi.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapi.domain.MembershipRole;
import nl.jensvanrozendaal.sharedlistsapi.service.GroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

record CreateGroupRequest(@NotBlank String name, @Email String creatorEmail, @NotBlank String creatorDisplayName) {
}

record AddMemberRequest(@Email String requesterEmail, @Email String memberEmail, @NotBlank String memberDisplayName,
                        MembershipRole role) {
}

@RestController
@RequestMapping("/api/groups")
@Validated
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<Group> create(@RequestBody CreateGroupRequest req) {
        Group g = groupService.createGroup(req.name(), req.creatorEmail(), req.creatorDisplayName());
        return ResponseEntity.ok(g);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<GroupMembership> addMember(@PathVariable Long id, @RequestBody AddMemberRequest req) {
        GroupMembership m = groupService.addMember(id, req.requesterEmail(), req.memberEmail(), req.memberDisplayName(), req.role());
        return ResponseEntity.ok(m);
    }

    @GetMapping("/test")
    public String test() {

        return "<h1>Test succesfully called</h1>";
    }
}
