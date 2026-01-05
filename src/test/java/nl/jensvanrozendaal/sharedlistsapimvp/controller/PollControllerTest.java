package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollOption;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreatePollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.VoteRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.service.PollService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class PollControllerTest {

    PollService pollService;
    PollController controller;
    Authentication auth;

    @BeforeEach
    void setUp() {
        pollService = Mockito.mock(PollService.class);
        controller = new PollController(pollService);
        auth = Mockito.mock(Authentication.class);
        when(auth.getName()).thenReturn("alice");
    }

    @Test
    void createPoll_calls_service_and_returns_response() {
        UUID groupId = UUID.randomUUID();
        CreatePollRequest req = new CreatePollRequest();
        // create a minimal poll
        Poll poll = new Poll();
        poll.setId(UUID.randomUUID());
        // set createdBy so PollResponse.from does not NPE
        nl.jensvanrozendaal.sharedlistsapimvp.domain.User creator = new nl.jensvanrozendaal.sharedlistsapimvp.domain.User();
        creator.setId(UUID.randomUUID());
        poll.setCreatedBy(creator);
        // ensure options list present
        PollOption opt = new PollOption("o");
        opt.setId(UUID.randomUUID());
        poll.addOption(opt);

        when(pollService.createPoll(eq(groupId), eq("alice"), any())).thenReturn(poll);
        when(pollService.getUserVote(eq(poll.getId()), eq("alice"))).thenReturn(null);

        ResponseEntity<?> resp = controller.createPoll(groupId, req, auth);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }

    @Test
    void getPoll_calls_service_and_returns_response() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        Poll poll = new Poll();
        poll.setId(pollId);
        nl.jensvanrozendaal.sharedlistsapimvp.domain.User creator = new nl.jensvanrozendaal.sharedlistsapimvp.domain.User();
        creator.setId(UUID.randomUUID());
        poll.setCreatedBy(creator);
        PollOption opt = new PollOption("o");
        opt.setId(UUID.randomUUID());
        poll.addOption(opt);

        when(pollService.getPollById(pollId)).thenReturn(poll);
        when(pollService.getUserVote(eq(pollId), eq("alice"))).thenReturn(null);

        ResponseEntity<?> resp = controller.getPoll(groupId, pollId, auth);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }

    @Test
    void getPollsByGroup_calls_service_and_returns_list() {
        UUID groupId = UUID.randomUUID();
        Poll poll = new Poll();
        poll.setId(UUID.randomUUID());
        nl.jensvanrozendaal.sharedlistsapimvp.domain.User creator = new nl.jensvanrozendaal.sharedlistsapimvp.domain.User();
        creator.setId(UUID.randomUUID());
        poll.setCreatedBy(creator);
        PollOption opt = new PollOption("o");
        opt.setId(UUID.randomUUID());
        poll.addOption(opt);

        when(pollService.getPollsByGroup(eq(groupId))).thenReturn(List.of(poll));
        when(pollService.getUserVote(any(UUID.class), eq("alice"))).thenReturn(null);

        ResponseEntity<?> resp = controller.getPollsByGroup(groupId, auth);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
    }

    @Test
    void vote_calls_service_and_returns_ok() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        VoteRequest req = new VoteRequest();
        req.setOptionId(UUID.randomUUID());

        ResponseEntity<Void> resp = controller.vote(groupId, pollId, req, auth);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        Mockito.verify(pollService).vote(eq(pollId), eq(req.getOptionId()), eq("alice"));
    }
}
