package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.CalendarItemJpaRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarServiceImplTest {

    @Mock
    private CalendarItemJpaRepository repository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private GroupRepository groupRepository;
    @Mock
    private nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository groupMembershipRepository;

    @InjectMocks
    private CalendarServiceImpl service;

    private Instant now;
    private Instant later;

    @BeforeEach
    void setUp() {
        now = Instant.parse("2024-01-01T10:00:00Z");
        later = now.plusSeconds(3600);
        // Ensure a clean security context before each test
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("create() slaat geldig item op")
    void create_valid_saves() {
        CalendarItem saved = new CalendarItem(UUID.randomUUID(), "Title", "Desc", now, later);
        when(repository.save(any(CalendarItem.class))).thenReturn(saved);

        CalendarItem result = service.create("Title", "Desc", now, later);

        assertThat(result).isEqualTo(saved);
        ArgumentCaptor<CalendarItem> captor = ArgumentCaptor.forClass(CalendarItem.class);
        verify(repository).save(captor.capture());
        CalendarItem toSave = captor.getValue();
        assertThat(toSave.getTitle()).isEqualTo("Title");
        assertThat(toSave.getStartAt()).isEqualTo(now);
        assertThat(toSave.getEndAt()).isEqualTo(later);
    }

    @Test
    @DisplayName("create() faalt bij lege titel")
    void create_invalid_title() {
        assertThatThrownBy(() -> service.create("  ", "Desc", now, later))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Title cannot be empty");
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("create() faalt bij null tijden")
    void create_null_times() {
        assertThatThrownBy(() -> service.create("Title", "Desc", null, later))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start and end time cannot be null");
        assertThatThrownBy(() -> service.create("Title", "Desc", now, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start and end time cannot be null");
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("create() faalt wanneer start na end is")
    void create_start_after_end() {
        assertThatThrownBy(() -> service.create("Title", "Desc", later, now))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Start time must be before end time");
        verifyNoInteractions(repository);
    }

    @Test
    @DisplayName("update() past velden aan en slaat op")
    void update_happy_path() {
        UUID id = UUID.randomUUID();
        CalendarItem existing = new CalendarItem(id, "Old", "OldD", now, later);
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any(CalendarItem.class))).thenAnswer(inv -> inv.getArgument(0));

        Instant newStart = now.plusSeconds(60);
        Instant newEnd = later.plusSeconds(60);
        CalendarItem updated = service.update(id, "New", "NewD", newStart, newEnd);

        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getDescription()).isEqualTo("NewD");
        assertThat(updated.getStartAt()).isEqualTo(newStart);
        assertThat(updated.getEndAt()).isEqualTo(newEnd);
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("update() faalt wanneer item niet bestaat")
    void update_missing_item() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(id, "t", "d", now, later))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Calendar item not found");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findInRange() valideert parameters en vraagt repo")
    void findInRange_validates_and_queries() {
        when(repository.findByRange(now, later)).thenReturn(List.of());
        assertThat(service.findInRange(now, later)).isEmpty();

        assertThatThrownBy(() -> service.findInRange(null, later))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("From and to cannot be null");
        assertThatThrownBy(() -> service.findInRange(now, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("From and to cannot be null");
        assertThatThrownBy(() -> service.findInRange(later, now))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("From must be before to");
    }

    @Test
    @DisplayName("delete() verwijdert bestaand item en faalt voor onbekende id")
    void delete_behaviour() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        service.delete(id);
        verify(repository).deleteById(id);

        UUID id2 = UUID.randomUUID();
        when(repository.existsById(id2)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(id2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Calendar item not found");
        verify(repository, never()).deleteById(id2);
    }

    @Nested
    class CreateForGroupTests {
        @Test
        @DisplayName("createForGroup() valideert input")
        void validations() {
            UUID gid = UUID.randomUUID();
            assertThatThrownBy(() -> service.createForGroup(null, "t", "d", now, later))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Group id cannot be null");
            assertThatThrownBy(() -> service.createForGroup(gid, " ", "d", now, later))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Title cannot be empty");
            assertThatThrownBy(() -> service.createForGroup(gid, "t", "d", null, later))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Start and end time cannot be null");
            assertThatThrownBy(() -> service.createForGroup(gid, "t", "d", now, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Start and end time cannot be null");
            assertThatThrownBy(() -> service.createForGroup(gid, "t", "d", later, now))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Start time must be before end time");
        }

        @Test
        @DisplayName("createForGroup() faalt wanneer groep niet bestaat")
        void group_not_found() {
            UUID gid = UUID.randomUUID();
            when(groupRepository.findById(gid)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> service.createForGroup(gid, "t", "d", now, later))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Group not found with id");
        }

        @Test
        @DisplayName("createForGroup() koppelt item aan groep en slaat op")
        void happy_path() {
            UUID gid = UUID.randomUUID();
            Group group = new Group();
            when(groupRepository.findById(gid)).thenReturn(Optional.of(group));
            when(repository.save(any(CalendarItem.class))).thenAnswer(inv -> inv.getArgument(0));

            CalendarItem created = service.createForGroup(gid, "t", "d", now, later);
            assertThat(created.getGroup()).isSameAs(group);
            verify(repository).save(created);
        }
    }

    @Test
    @DisplayName("getItemsForCurrentUser() gebruikt SecurityContext en repo")
    void getItemsForCurrentUser_uses_security_context() {
        // Arrange security context
        SecurityContext context = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(context.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("alice");
        SecurityContextHolder.setContext(context);

        User user = new User();
        user.setUsername("alice");
        // return Optional<User> from repository mock
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(repository.findByGroupUsersContains(user)).thenReturn(List.of());

        // Act
        List<CalendarItem> result = service.getItemsForCurrentUser();

        // Assert
        assertThat(result).isEmpty();
        verify(userRepository).findByUsername("alice");
        verify(repository).findByGroupUsersContains(user);
    }

    @Test
    @DisplayName("findAllForGroup() valideert en vraagt repo met username")
    void findAllForGroup_validates_and_queries() {
        assertThatThrownBy(() -> service.findAllForGroup(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Group id cannot be null");

        SecurityContext context = mock(SecurityContext.class);
        Authentication authentication = mock(Authentication.class);
        when(context.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("bob");
        SecurityContextHolder.setContext(context);

        UUID gid = UUID.randomUUID();
        when(repository.findForUserAndGroup(gid, "bob")).thenReturn(List.of());
        List<CalendarItem> items = service.findAllForGroup(gid);
        assertThat(items).isEmpty();
        verify(repository).findForUserAndGroup(gid, "bob");
    }

    @Test
    @DisplayName("findAll() proxy naar repository")
    void findAll_proxies_to_repo() {
        when(repository.findAll()).thenReturn(List.of(new CalendarItem()));
        assertThat(service.findAll()).hasSize(1);
        verify(repository).findAll();
    }

    @Test
    @DisplayName("updateForGroup() updates item when user has permission")
    void updateForGroup_happy_path() {
        UUID itemId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        String username = "testuser";

        Group group = new Group();
        group.setId(groupId);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername(username);

        nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupMembership membership =
                new nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupMembership();
        membership.setRole(nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupRole.ADMIN);

        CalendarItem existingItem = new CalendarItem(itemId, "Old", "OldD", now, later);
        existingItem.setGroup(group);

        when(repository.findById(itemId)).thenReturn(Optional.of(existingItem));
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(groupMembershipRepository.findByUserAndGroup(user, group)).thenReturn(Optional.of(membership));
        when(repository.save(any(CalendarItem.class))).thenAnswer(inv -> inv.getArgument(0));

        Instant newStart = now.plusSeconds(120);
        Instant newEnd = later.plusSeconds(120);

        CalendarItem result = service.updateForGroup(itemId, groupId, username, "New", "NewD", newStart, newEnd);

        assertThat(result.getTitle()).isEqualTo("New");
        assertThat(result.getDescription()).isEqualTo("NewD");
        assertThat(result.getStartAt()).isEqualTo(newStart);
        assertThat(result.getEndAt()).isEqualTo(newEnd);
        verify(repository).save(existingItem);
    }

    @Test
    @DisplayName("get() returns item when found")
    void get_returns_item() {
        UUID id = UUID.randomUUID();
        CalendarItem item = new CalendarItem(id, "Title", "Desc", now, later);
        when(repository.findById(id)).thenReturn(Optional.of(item));

        CalendarItem result = service.get(id);

        assertThat(result).isEqualTo(item);
        verify(repository).findById(id);
    }

    @Test
    @DisplayName("get() throws when item not found")
    void get_throws_when_not_found() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Calendar item not found");
    }
}
