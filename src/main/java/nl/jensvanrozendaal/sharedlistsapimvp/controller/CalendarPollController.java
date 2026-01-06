package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarPoll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarPollResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreateCalendarPollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.service.CalendarPollService;
import nl.jensvanrozendaal.sharedlistsapimvp.service.PollService;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.mapper.CalendarItemMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/calendar-polls")
public class CalendarPollController {

    private final CalendarPollService calendarPollService;
    private final PollService pollService;

    public CalendarPollController(CalendarPollService calendarPollService, PollService pollService) {
        this.calendarPollService = calendarPollService;
        this.pollService = pollService;
    }

    @PostMapping
    public ResponseEntity<CalendarPollResponse> createCalendarPoll(
            @PathVariable UUID groupId,
            @RequestBody CreateCalendarPollRequest request,
            Authentication authentication) {
        CalendarPoll poll = calendarPollService.createCalendarPoll(groupId, authentication.getName(), request);
        PollVote userVote = pollService.getUserVote(poll.getId(), authentication.getName());
        return ResponseEntity.ok(CalendarPollResponse.from(poll, userVote));
    }

    @GetMapping("/{pollId}")
    public ResponseEntity<CalendarPollResponse> getCalendarPoll(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            Authentication authentication) {
        CalendarPoll poll = calendarPollService.getCalendarPollById(pollId);
        PollVote userVote = pollService.getUserVote(pollId, authentication.getName());
        return ResponseEntity.ok(CalendarPollResponse.from(poll, userVote));
    }

    @GetMapping
    public ResponseEntity<List<CalendarPollResponse>> getCalendarPollsByGroup(
            @PathVariable UUID groupId,
            Authentication authentication) {
        List<CalendarPoll> polls = calendarPollService.getCalendarPollsByGroup(groupId);
        String username = authentication.getName();
        List<CalendarPollResponse> responses = polls.stream()
                .map(poll -> CalendarPollResponse.from(poll, pollService.getUserVote(poll.getId(), username)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{pollId}")
    public ResponseEntity<CalendarPollResponse> updateCalendarPoll(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            @RequestBody CreateCalendarPollRequest request,
            Authentication authentication) {
        CalendarPoll poll = calendarPollService.updateCalendarPoll(pollId, authentication.getName(), request);
        PollVote userVote = pollService.getUserVote(poll.getId(), authentication.getName());
        return ResponseEntity.ok(CalendarPollResponse.from(poll, userVote));
    }

    /**
     * Convert the winning option (most votes) to a calendar item
     */
    @PostMapping("/{pollId}/convert")
    public ResponseEntity<CalendarItemResponse> convertWinningOptionToCalendar(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            Authentication authentication) {
        CalendarItem item = calendarPollService.convertToCalendarItem(pollId, authentication.getName());
        return ResponseEntity.ok(CalendarItemMapper.toResponse(item));
    }

    /**
     * Convert a specific option to a calendar item
     */
    @PostMapping("/{pollId}/convert/{optionId}")
    public ResponseEntity<CalendarItemResponse> convertOptionToCalendar(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            @PathVariable UUID optionId,
            Authentication authentication) {
        CalendarItem item = calendarPollService.convertOptionToCalendarItem(pollId, optionId, authentication.getName());
        return ResponseEntity.ok(CalendarItemMapper.toResponse(item));
    }
}

