package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CalendarItemRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.CalendarService;
import nl.jensvanrozendaal.sharedlistsapimvp.service.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CalendarItemControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private CalendarService calendarService;
    private GroupService groupService;
    private UserRepository userRepository;

    @BeforeEach
    void setupAuth() {
        calendarService = Mockito.mock(CalendarService.class);
        groupService = Mockito.mock(GroupService.class);
        userRepository = Mockito.mock(UserRepository.class);
        CalendarItemController controller = new CalendarItemController(calendarService, groupService, userRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        // Support Java 8 time (Instant) serialization
        com.fasterxml.jackson.datatype.jsr310.JavaTimeModule timeModule = new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule();
        objectMapper.registerModule(timeModule);
        objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "pw")
        );
        // userRepository.findByUsername now returns Optional<User>
        when(userRepository.findByUsername("alice")).thenReturn(java.util.Optional.of(new User(null, "alice", "pw", "ROLE_USER")));
    }

    @Test
    void addForGroup_creates_andReturns201WithLocation() throws Exception {
        UUID groupId = UUID.randomUUID();
        CalendarItemRequest req = new CalendarItemRequest(
                "Title", "Desc",
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2024-01-01T01:00:00Z")
        );

        CalendarItem saved = new CalendarItem(req.title(), req.description(), req.startAt(), req.endAt());
        saved.setId(UUID.randomUUID());
        when(calendarService.createForGroup(eq(groupId), anyString(), anyString(), any(), any()))
                .thenReturn(saved);

        mockMvc.perform(post("/api/v1/groups/" + groupId + "/calendar/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/calendar/items/" + saved.getId()));
    }

    @Test
    void getAllItemsForGroup_forbiddenWhenUserNotInGroup() throws Exception {
        UUID groupId = UUID.randomUUID();
        Group g = new Group();
        g.setUsers(new java.util.HashSet<>()); // alice not a member
        when(groupService.getById(groupId)).thenReturn(g);

        mockMvc.perform(get("/api/v1/groups/" + groupId + "/calendar/items"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getAllItemsForGroup_ok_whenMember() throws Exception {
        UUID groupId = UUID.randomUUID();
        Group g = new Group();
        java.util.HashSet<User> members = new java.util.HashSet<>();
        members.add(new User(null, "alice", "pw", "ROLE_USER"));
        g.setUsers(members);
        when(groupService.getById(groupId)).thenReturn(g);
        CalendarItem item = new CalendarItem("T", "D", Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-01T01:00:00Z"));
        item.setId(UUID.randomUUID());
        when(calendarService.findAllForGroup(groupId)).thenReturn(List.of(item));

        mockMvc.perform(get("/api/v1/groups/" + groupId + "/calendar/items"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteItem_callsServiceAndReturnsOk() throws Exception {
        UUID itemId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/calendar/items/" + itemId))
                .andExpect(status().isOk());

        verify(calendarService).delete(itemId);
    }

    @Test
    void updateForGroup_updatesAndReturnsItem() throws Exception {
        UUID groupId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        CalendarItemRequest req = new CalendarItemRequest(
                "Updated Title", "Updated Desc",
                Instant.parse("2024-01-02T00:00:00Z"),
                Instant.parse("2024-01-02T02:00:00Z")
        );

        CalendarItem updated = new CalendarItem(req.title(), req.description(), req.startAt(), req.endAt());
        updated.setId(itemId);

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken("alice", "pw");

        when(calendarService.updateForGroup(eq(itemId), eq(groupId), eq("alice"),
                anyString(), anyString(), any(), any()))
                .thenReturn(updated);

        mockMvc.perform(put("/api/v1/groups/" + groupId + "/calendar/items/" + itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req))
                        .principal(auth))
                .andExpect(status().isOk());

        verify(calendarService).updateForGroup(eq(itemId), eq(groupId), eq("alice"),
                eq("Updated Title"), eq("Updated Desc"), any(), any());
    }
}
