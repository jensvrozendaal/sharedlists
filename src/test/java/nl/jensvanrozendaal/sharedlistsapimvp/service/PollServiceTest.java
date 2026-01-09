package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.*;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreatePollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PollServiceTest {

    PollRepository pollRepository;
    PollOptionRepository optionRepository;
    PollVoteRepository voteRepository;
    UserRepository userRepository;
    GroupRepository groupRepository;
    GroupMembershipRepository groupMembershipRepository;
    PollService service;

    @BeforeEach
    void setUp() {
        pollRepository = Mockito.mock(PollRepository.class);
        optionRepository = Mockito.mock(PollOptionRepository.class);
        voteRepository = Mockito.mock(PollVoteRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        groupRepository = Mockito.mock(GroupRepository.class);
        groupMembershipRepository = Mockito.mock(GroupMembershipRepository.class);
        
        service = new PollService(pollRepository, optionRepository, voteRepository,
                userRepository, groupRepository, groupMembershipRepository);
        service.setSelf(service);
    }

    @Test
    void createPoll_creates_and_saves_poll() {
        UUID groupId = UUID.randomUUID();
        String username = "testuser";
        
        CreatePollRequest request = new CreatePollRequest();
        request.setTitle("Test Poll");
        request.setDescription("Description");
        request.setExpiresAt(OffsetDateTime.now().plusDays(7));
        request.setOptions(List.of("Option 1", "Option 2"));

        Group group = new Group();
        group.setId(groupId);
        
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(pollRepository.save(any(Poll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Poll result = service.createPoll(groupId, username, request);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Poll");
        assertThat(result.getOptions()).hasSize(2);
        verify(pollRepository).save(any(Poll.class));
    }

    @Test
    void createPoll_throws_exception_when_group_not_found() {
        UUID groupId = UUID.randomUUID();
        CreatePollRequest request = new CreatePollRequest();
        
        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createPoll(groupId, "testuser", request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Group not found");
    }

    @Test
    void getUserVote_returns_vote_when_found() {
        UUID pollId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String username = "testuser";
        
        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        PollVote vote = new PollVote();
        vote.setId(UUID.randomUUID());

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(voteRepository.findByPollIdAndUserId(pollId, userId)).thenReturn(Optional.of(vote));

        PollVote result = service.getUserVote(pollId, username);

        assertThat(result).isNotNull().isEqualTo(vote);
    }

    @Test
    void getUserVote_returns_null_when_user_not_found() {
        UUID pollId = UUID.randomUUID();
        
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        PollVote result = service.getUserVote(pollId, "nonexistent");

        assertThat(result).isNull();
    }

    @Test
    void getPollById_returns_poll_when_found() {
        UUID pollId = UUID.randomUUID();
        Poll poll = new Poll();
        poll.setId(pollId);
        
        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));

        Poll result = service.getPollById(pollId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(pollId);
    }

    @Test
    void getPollById_throws_exception_when_not_found() {
        UUID pollId = UUID.randomUUID();
        
        when(pollRepository.findById(pollId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPollById(pollId))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Poll not found");
    }

    @Test
    void getPollsByGroup_returns_polls_for_group() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        Poll poll1 = new Poll();
        Poll poll2 = new Poll();
        List<Poll> polls = List.of(poll1, poll2);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(pollRepository.findByGroupOrderByCreatedAtDesc(group)).thenReturn(polls);

        List<Poll> result = service.getPollsByGroup(groupId);

        assertThat(result).hasSize(2);
        verify(pollRepository).findByGroupOrderByCreatedAtDesc(group);
    }

    @Test
    void vote_creates_new_vote_when_user_hasnt_voted() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String username = "testuser";

        Poll poll = new Poll();
        poll.setId(pollId);

        PollOption option = new PollOption("Option 1");
        option.setId(optionId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(optionRepository.findByIdAndPollId(optionId, pollId)).thenReturn(Optional.of(option));
        when(voteRepository.findByPollIdAndUserId(pollId, userId)).thenReturn(Optional.empty());

        service.vote(pollId, optionId, username);

        verify(voteRepository).save(any(PollVote.class));
    }

    @Test
    void vote_updates_vote_when_user_changes_vote() {
        UUID pollId = UUID.randomUUID();
        UUID oldOptionId = UUID.randomUUID();
        UUID newOptionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        String username = "testuser";

        Poll poll = new Poll();
        poll.setId(pollId);

        PollOption oldOption = new PollOption("Old Option");
        oldOption.setId(oldOptionId);

        PollOption newOption = new PollOption("New Option");
        newOption.setId(newOptionId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        PollVote existingVote = new PollVote();
        existingVote.setId(UUID.randomUUID());
        existingVote.setPoll(poll);
        existingVote.setOption(oldOption);
        existingVote.setUser(user);
        oldOption.getVotes().add(existingVote);

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(optionRepository.findByIdAndPollId(newOptionId, pollId)).thenReturn(Optional.of(newOption));
        when(voteRepository.findByPollIdAndUserId(pollId, userId)).thenReturn(Optional.of(existingVote));

        service.vote(pollId, newOptionId, username);

        verify(voteRepository).delete(existingVote);
        verify(voteRepository).flush();
        verify(voteRepository).save(any(PollVote.class));
    }

    @Test
    void updatePoll_updates_and_saves_poll() {
        UUID pollId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        String username = "adminuser";

        Group group = new Group();
        group.setId(groupId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        Poll poll = new Poll();
        poll.setId(pollId);
        poll.setTitle("Old Title");
        poll.setGroup(group);

        GroupMembership membership = new GroupMembership();
        membership.setRole(GroupRole.ADMIN);

        CreatePollRequest request = new CreatePollRequest();
        request.setTitle("New Title");
        request.setDescription("New Description");
        request.setExpiresAt(OffsetDateTime.now().plusDays(7));

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(groupMembershipRepository.findByUserAndGroup(user, group)).thenReturn(Optional.of(membership));
        when(pollRepository.save(any(Poll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Poll result = service.updatePoll(pollId, username, request);

        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getDescription()).isEqualTo("New Description");
        verify(pollRepository).save(poll);
    }

    @Test
    void updatePoll_throws_exception_when_user_not_admin() {
        UUID pollId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        String username = "regularuser";

        Group group = new Group();
        group.setId(groupId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        Poll poll = new Poll();
        poll.setId(pollId);
        poll.setGroup(group);

        GroupMembership membership = new GroupMembership();
        membership.setRole(GroupRole.USER);

        CreatePollRequest request = new CreatePollRequest();

        when(pollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(groupMembershipRepository.findByUserAndGroup(user, group)).thenReturn(Optional.of(membership));

        assertThatThrownBy(() -> service.updatePoll(pollId, username, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only admins or owners can update polls");
    }
}
