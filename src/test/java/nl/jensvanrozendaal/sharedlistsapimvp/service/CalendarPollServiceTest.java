package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.*;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarPollOptionRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreateCalendarPollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CalendarPollServiceTest {

    CalendarPollRepository calendarPollRepository;
    PollOptionRepository optionRepository;
    UserRepository userRepository;
    GroupRepository groupRepository;
    CalendarItemJpaRepository calendarItemRepository;
    GroupMembershipRepository groupMembershipRepository;
    CalendarPollService service;

    @BeforeEach
    void setUp() {
        calendarPollRepository = Mockito.mock(CalendarPollRepository.class);
        optionRepository = Mockito.mock(PollOptionRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        groupRepository = Mockito.mock(GroupRepository.class);
        calendarItemRepository = Mockito.mock(CalendarItemJpaRepository.class);
        groupMembershipRepository = Mockito.mock(GroupMembershipRepository.class);
        
        service = new CalendarPollService(calendarPollRepository, optionRepository,
                userRepository, groupRepository, calendarItemRepository, groupMembershipRepository);
        service.setSelf(service);
    }

    @Test
    void createCalendarPoll_creates_and_saves_poll() {
        UUID groupId = UUID.randomUUID();
        String username = "testuser";
        
        CalendarPollOptionRequest optionReq = new CalendarPollOptionRequest();
        optionReq.setText("Option 1");
        optionReq.setStartDateTime(Instant.now());
        optionReq.setEndDateTime(Instant.now().plusSeconds(3600));
        
        CreateCalendarPollRequest request = new CreateCalendarPollRequest();
        request.setTitle("Test Calendar Poll");
        request.setDescription("Description");
        request.setCalendarDescription("Calendar Desc");
        request.setExpiresAt(OffsetDateTime.now().plusDays(7));
        request.setOptions(List.of(optionReq));

        Group group = new Group();
        group.setId(groupId);
        
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(calendarPollRepository.save(any(CalendarPoll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CalendarPoll result = service.createCalendarPoll(groupId, username, request);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Calendar Poll");
        assertThat(result.getOptions()).hasSize(1);
        verify(calendarPollRepository).save(any(CalendarPoll.class));
    }

    @Test
    void createCalendarPoll_throws_exception_when_group_not_found() {
        UUID groupId = UUID.randomUUID();
        CreateCalendarPollRequest request = new CreateCalendarPollRequest();
        
        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createCalendarPoll(groupId, "testuser", request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Group not found");
    }

    @Test
    void getCalendarPollById_returns_poll_when_found() {
        UUID pollId = UUID.randomUUID();
        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        
        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));

        CalendarPoll result = service.getCalendarPollById(pollId);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(pollId);
    }

    @Test
    void getCalendarPollById_throws_exception_when_not_found() {
        UUID pollId = UUID.randomUUID();
        
        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getCalendarPollById(pollId))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Calendar poll not found");
    }

    @Test
    void getCalendarPollsByGroup_returns_polls_for_group() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        CalendarPoll poll1 = new CalendarPoll();
        CalendarPoll poll2 = new CalendarPoll();
        List<CalendarPoll> polls = List.of(poll1, poll2);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(calendarPollRepository.findByGroupOrderByCreatedAtDesc(group)).thenReturn(polls);

        List<CalendarPoll> result = service.getCalendarPollsByGroup(groupId);

        assertThat(result).hasSize(2);
        verify(calendarPollRepository).findByGroupOrderByCreatedAtDesc(group);
    }

    @Test
    void convertToCalendarItem_converts_winning_option() {
        UUID pollId = UUID.randomUUID();
        String username = "testuser";

        Group group = new Group();
        group.setId(UUID.randomUUID());

        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        poll.setTitle("Test Poll");
        poll.setDescription("Description");
        poll.setGroup(group);
        poll.setConvertedToCalendar(false);

        PollOption option1 = new PollOption("Option 1");
        option1.setId(UUID.randomUUID());
        option1.setStartDateTime(Instant.now());
        option1.setEndDateTime(Instant.now().plusSeconds(3600));
        
        PollOption option2 = new PollOption("Option 2");
        option2.setId(UUID.randomUUID());
        option2.setStartDateTime(Instant.now());
        option2.setEndDateTime(LocalDateTime.now().plusDays(1).plusHours(1).toInstant(OffsetDateTime.now().getOffset()));

        // Add votes to option1 to make it the winner
        PollVote vote1 = new PollVote();
        PollVote vote2 = new PollVote();
        option1.getVotes().add(vote1);
        option1.getVotes().add(vote2);
        
        poll.addOption(option1);
        poll.addOption(option2);

        CalendarItem savedItem = new CalendarItem();
        savedItem.setId(UUID.randomUUID());
        savedItem.setTitle(poll.getTitle());

        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(calendarItemRepository.save(any(CalendarItem.class))).thenReturn(savedItem);
        when(calendarPollRepository.save(any(CalendarPoll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CalendarItem result = service.convertToCalendarItem(pollId, username);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(savedItem.getId());
        verify(calendarItemRepository).save(any(CalendarItem.class));
        verify(calendarPollRepository).save(poll);
    }

    @Test
    void convertToCalendarItem_throws_exception_when_already_converted() {
        UUID pollId = UUID.randomUUID();
        
        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        poll.setConvertedToCalendar(true);

        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));

        assertThatThrownBy(() -> service.convertToCalendarItem(pollId, "testuser"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Poll already converted to calendar item");
    }

    @Test
    void convertOptionToCalendarItem_converts_specific_option() {
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();
        String username = "testuser";

        Group group = new Group();
        group.setId(UUID.randomUUID());

        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        poll.setTitle("Test Poll");
        poll.setDescription("Description");
        poll.setGroup(group);
        poll.setConvertedToCalendar(false);

        PollOption option = new PollOption("Option 1");
        option.setId(optionId);
        option.setStartDateTime(Instant.now());
        option.setEndDateTime(Instant.now().plusSeconds(3600));
        poll.addOption(option);

        CalendarItem savedItem = new CalendarItem();
        savedItem.setId(UUID.randomUUID());

        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(optionRepository.findByIdAndPollId(optionId, pollId)).thenReturn(Optional.of(option));
        when(calendarItemRepository.save(any(CalendarItem.class))).thenReturn(savedItem);
        when(calendarPollRepository.save(any(CalendarPoll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CalendarItem result = service.convertOptionToCalendarItem(pollId, optionId, username);

        assertThat(result).isNotNull();
        verify(calendarItemRepository).save(any(CalendarItem.class));
    }

    @Test
    void updateCalendarPoll_updates_and_saves_poll() {
        UUID pollId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        String username = "adminuser";

        Group group = new Group();
        group.setId(groupId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        poll.setTitle("Old Title");
        poll.setGroup(group);

        GroupMembership membership = new GroupMembership();
        membership.setRole(GroupRole.ADMIN);

        CreateCalendarPollRequest request = new CreateCalendarPollRequest();
        request.setTitle("New Title");
        request.setDescription("New Description");
        request.setCalendarDescription("New Calendar Desc");
        request.setExpiresAt(OffsetDateTime.now().plusDays(7));

        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(groupMembershipRepository.findByUserAndGroup(user, group)).thenReturn(Optional.of(membership));
        when(calendarPollRepository.save(any(CalendarPoll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CalendarPoll result = service.updateCalendarPoll(pollId, username, request);

        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getDescription()).isEqualTo("New Description");
        verify(calendarPollRepository).save(poll);
    }

    @Test
    void updateCalendarPoll_throws_exception_when_user_not_admin() {
        UUID pollId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        String username = "regularuser";

        Group group = new Group();
        group.setId(groupId);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);

        CalendarPoll poll = new CalendarPoll();
        poll.setId(pollId);
        poll.setGroup(group);

        GroupMembership membership = new GroupMembership();
        membership.setRole(GroupRole.USER);

        CreateCalendarPollRequest request = new CreateCalendarPollRequest();

        when(calendarPollRepository.findById(pollId)).thenReturn(Optional.of(poll));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(groupMembershipRepository.findByUserAndGroup(user, group)).thenReturn(Optional.of(membership));

        assertThatThrownBy(() -> service.updateCalendarPoll(pollId, username, request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Only admins or owners can update polls");
    }
}
