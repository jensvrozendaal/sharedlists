package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreatePollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.PollResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.VoteRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.service.PollService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups/{groupId}/polls")
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @PostMapping
    public ResponseEntity<PollResponse> createPoll(
            @PathVariable UUID groupId,
            @RequestBody CreatePollRequest request,
            Authentication authentication) {
        Poll poll = pollService.createPoll(groupId, authentication.getName(), request);
        return ResponseEntity.ok(PollResponse.from(poll));
    }

    @GetMapping
    public ResponseEntity<List<PollResponse>> getPollsByGroup(@PathVariable UUID groupId) {
        List<Poll> polls = pollService.getPollsByGroup(groupId);
        return ResponseEntity.ok(polls.stream()
                .map(PollResponse::from)
                .collect(Collectors.toList()));
    }

    @GetMapping("/{pollId}")
    public ResponseEntity<PollResponse> getPoll(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId) {
        Poll poll = pollService.getPollById(pollId);
        return ResponseEntity.ok(PollResponse.from(poll));
    }

    @PostMapping("/{pollId}/vote")
    public ResponseEntity<Void> vote(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            @RequestBody VoteRequest request,
            Authentication authentication) {
        pollService.vote(pollId, request.getOptionId(), authentication.getName());
        return ResponseEntity.ok().build();
    }
}
