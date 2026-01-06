package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import jakarta.validation.Valid;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarItemRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.mapper.CalendarItemMapper;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.CalendarService;
import nl.jensvanrozendaal.sharedlistsapimvp.service.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Validated
public class CalendarItemController {

    private final CalendarService service;
    private final GroupService groupService;
    private final UserRepository userRepository;

    public CalendarItemController(CalendarService service,
                                  GroupService groupService,
                                  UserRepository userRepository) {
        this.service = service;
        this.groupService = groupService;
        this.userRepository = userRepository;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    /**
     * Create a new calendar item for a given group
     */
    @PostMapping("/groups/{groupId}/calendar/items")
    public ResponseEntity<CalendarItemResponse> addForGroup(
            @PathVariable UUID groupId,
            @Valid @RequestBody CalendarItemRequest body
    ) {
        CalendarItem saved = service.createForGroup(
                groupId,
                body.title(),
                body.description(),
                body.startAt(),
                body.endAt()
        );
        CalendarItemResponse response = CalendarItemMapper.toResponse(saved);
        return ResponseEntity
                .created(URI.create("/api/v1/calendar/items/" + response.id()))
                .body(response);
    }

    /**
     * Get all calendar items for a given group, only if current user is a member
     */
    @GetMapping("/groups/{groupId}/calendar/items")
    public ResponseEntity<List<CalendarItemResponse>> getAllItemsForGroup(@PathVariable UUID groupId) {

        Group group = groupService.getById(groupId);
        User user = currentUser();

        if (!group.getUsers().contains(user)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<CalendarItemResponse> responses = service.findAllForGroup(groupId)
                .stream()
                .map(CalendarItemMapper::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/calendar/items/{itemId}")
    public ResponseEntity<Boolean> delItem(@PathVariable UUID itemId) {
        // Test log "DELETE  item Called!
        service.delete(itemId);
        return ResponseEntity.ok(true);
    }

    /**
     * Update a calendar item (only admins/owners can do this)
     */
    @PutMapping("/groups/{groupId}/calendar/items/{itemId}")
    public ResponseEntity<CalendarItemResponse> updateForGroup(
            @PathVariable UUID groupId,
            @PathVariable UUID itemId,
            @Valid @RequestBody CalendarItemRequest body,
            Authentication authentication
    ) {
        CalendarItem updated = service.updateForGroup(
                itemId,
                groupId,
                authentication.getName(),
                body.title(),
                body.description(),
                body.startAt(),
                body.endAt()
        );
        CalendarItemResponse response = CalendarItemMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }
}