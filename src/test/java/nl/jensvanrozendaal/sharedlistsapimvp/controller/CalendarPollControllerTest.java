package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarPoll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollOption;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarPollResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreateCalendarPollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.service.CalendarPollService;
import nl.jensvanrozendaal.sharedlistsapimvp.service.PollService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CalendarPollControllerTest {

    CalendarPollService calendarPollService;
    PollService pollService;
    CalendarPollController controller;
    Authentication auth;

    @BeforeEach
    void setUp() {
        calendarPollService = Mockito.mock(CalendarPollService.class);
        pollService = Mockito.mock(PollService.class);
        controller = new CalendarPollController(calendarPollService, pollService);
        auth = Mockito.mock(Authentication.class);
        when(auth.getName()).thenReturn("testuser");
    }

    private CalendarPoll createMockCalendarPoll() {
        CalendarPoll poll = new CalendarPoll();
        poll.setId(UUID.randomUUID());
        poll.setTitle("Test Calendar Poll");
        poll.setDescription("Test Description");
        
        nl.jensvanrozendaal.sharedlistsapimvp.domain.User creator = 
                new nl.jensvanrozendaal.sharedlistsapimvp.domain.User();
        creator.setId(UUID.randomUUID());
        poll.setCreatedBy(creator);
        
        PollOption option = new PollOption("Option 1");
        option.setId(UUID.randomUUID());
        poll.addOption(option);
        
        return poll;
    }

    @Test
    void createCalendarPoll_returns_created_poll() {
        UUID groupId = UUID.randomUUID();
        CreateCalendarPollRequest request = new CreateCalendarPollRequest();
        CalendarPoll poll = createMockCalendarPoll();

        when(calendarPollService.createCalendarPoll(eq(groupId), eq("testuser"), any()))
                .thenReturn(poll);
        when(pollService.getUserVote(poll.getId(), "testuser")).thenReturn(null);

        ResponseEntity<CalendarPollResponse> response = controller.createCalendarPoll(groupId, request, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        verify(calendarPollService).createCalendarPoll(eq(groupId), eq("testuser"), any());
    }

    @Test
    void getCalendarPoll_returns_poll() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        CalendarPoll poll = createMockCalendarPoll();
        poll.setId(pollId);

        when(calendarPollService.getCalendarPollById(pollId)).thenReturn(poll);
        when(pollService.getUserVote(pollId, "testuser")).thenReturn(null);

        ResponseEntity<CalendarPollResponse> response = controller.getCalendarPoll(groupId, pollId, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        verify(calendarPollService).getCalendarPollById(pollId);
    }

    @Test
    void getCalendarPollsByGroup_returns_list_of_polls() {
        UUID groupId = UUID.randomUUID();
        CalendarPoll poll1 = createMockCalendarPoll();
        CalendarPoll poll2 = createMockCalendarPoll();
        List<CalendarPoll> polls = List.of(poll1, poll2);

        when(calendarPollService.getCalendarPollsByGroup(groupId)).thenReturn(polls);
        when(pollService.getUserVote(any(UUID.class), eq("testuser"))).thenReturn(null);

        ResponseEntity<List<CalendarPollResponse>> response = controller.getCalendarPollsByGroup(groupId, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSize(2);
        verify(calendarPollService).getCalendarPollsByGroup(groupId);
    }

    @Test
    void updateCalendarPoll_returns_updated_poll() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        CreateCalendarPollRequest request = new CreateCalendarPollRequest();
        CalendarPoll poll = createMockCalendarPoll();

        when(calendarPollService.updateCalendarPoll(eq(pollId), eq("testuser"), any()))
                .thenReturn(poll);
        when(pollService.getUserVote(poll.getId(), "testuser")).thenReturn(null);

        ResponseEntity<CalendarPollResponse> response = controller.updateCalendarPoll(groupId, pollId, request, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        verify(calendarPollService).updateCalendarPoll(eq(pollId), eq("testuser"), any());
    }

    @Test
    void convertWinningOptionToCalendar_returns_calendar_item() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        
        CalendarItem item = new CalendarItem();
        item.setId(UUID.randomUUID());
        item.setTitle("Test Event");
        item.setStartAt(LocalDateTime.now().toInstant(ZoneOffset.ofHours(0)));
        item.setEndAt(LocalDateTime.now().plusHours(1).toInstant(ZoneOffset.ofHours(0)));

        when(calendarPollService.convertToCalendarItem(pollId, "testuser")).thenReturn(item);

        ResponseEntity<CalendarItemResponse> response = 
                controller.convertWinningOptionToCalendar(groupId, pollId, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        verify(calendarPollService).convertToCalendarItem(pollId, "testuser");
    }

    @Test
    void convertOptionToCalendar_returns_calendar_item() {
        UUID groupId = UUID.randomUUID();
        UUID pollId = UUID.randomUUID();
        UUID optionId = UUID.randomUUID();
        
        CalendarItem item = new CalendarItem();
        item.setId(UUID.randomUUID());
        item.setTitle("Test Event");
        item.setStartAt(LocalDateTime.now().toInstant(ZoneOffset.ofHours(0)));
        item.setEndAt(LocalDateTime.now().plusHours(1).toInstant(ZoneOffset.ofHours(0)));

        when(calendarPollService.convertOptionToCalendarItem(pollId, optionId, "testuser"))
                .thenReturn(item);

        ResponseEntity<CalendarItemResponse> response = 
                controller.convertOptionToCalendar(groupId, pollId, optionId, auth);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        verify(calendarPollService).convertOptionToCalendarItem(pollId, optionId, "testuser");
    }
}
