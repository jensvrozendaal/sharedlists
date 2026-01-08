package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;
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
@RequestMapping("/api/v1/groups/{groupId}/polls")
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
        PollVote userVote = pollService.getUserVote(poll.getId(), authentication.getName());
        return ResponseEntity.ok(PollResponse.from(poll, userVote));
    }

    @GetMapping("/{pollId}")
    public ResponseEntity<PollResponse> getPoll(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            Authentication authentication) {
        Poll poll = pollService.getPollById(pollId);
        PollVote userVote = pollService.getUserVote(pollId, authentication.getName());
        return ResponseEntity.ok(PollResponse.from(poll, userVote));
    }

    @GetMapping
    public ResponseEntity<List<PollResponse>> getPollsByGroup(
            @PathVariable UUID groupId,
            Authentication authentication) {
        List<Poll> polls = pollService.getPollsByGroup(groupId);
        String username = authentication.getName();
        List<PollResponse> responses = polls.stream()
                .map(poll -> PollResponse.from(poll, pollService.getUserVote(poll.getId(), username)))
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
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

    @PutMapping("/{pollId}")
    public ResponseEntity<PollResponse> updatePoll(
            @PathVariable UUID groupId,
            @PathVariable UUID pollId,
            @RequestBody CreatePollRequest request,
            Authentication authentication) {
        Poll poll = pollService.updatePoll(pollId, authentication.getName(), request);
        PollVote userVote = pollService.getUserVote(poll.getId(), authentication.getName());
        return ResponseEntity.ok(PollResponse.from(poll, userVote));
    }
}
