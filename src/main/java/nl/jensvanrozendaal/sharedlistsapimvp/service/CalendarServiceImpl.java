package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupRole;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.CalendarItemJpaRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CalendarServiceImpl implements CalendarService {

    private final CalendarItemJpaRepository repository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final GroupMembershipRepository groupMembershipRepository;

    public CalendarServiceImpl(
            CalendarItemJpaRepository repository,
            UserRepository userRepository,
            GroupRepository groupRepository,
            GroupMembershipRepository groupMembershipRepository
    ) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.groupMembershipRepository = groupMembershipRepository;
    }

    private boolean hasRole(User user, Group group, GroupRole... allowedRoles) {
        return groupMembershipRepository.findByUserAndGroup(user, group)
            .map(m -> {
                for (GroupRole role : allowedRoles) {
                    if (m.getRole() == role) return true;
                }
                return false;
            }).orElse(false);
    }

    public CalendarItem update(UUID id, String title, String description, Instant start, Instant end) {
        CalendarItem item = get(id);
        if (item == null) {
            throw new IllegalArgumentException("Calendar item not found with id: " + id);
        }
        item.setTitle(title);
        item.setDescription(description);
        item.setStartAt(start);
        item.setEndAt(end);
        return repository.save(item);
    }

    @Override
    public CalendarItem get(UUID id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public CalendarItem create(String title, String description, Instant start, Instant end) {
        // Validatie
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Maak nieuw item
        CalendarItem item = new CalendarItem(title, description, start, end);

        // Opslaan in database
        return repository.save(item);
    }

    public List<CalendarItem> getItemsForCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        return repository.findByGroupUsersContains(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarItem> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarItem> findInRange(Instant from, Instant to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("From and to cannot be null");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("From must be before to");
        }

        return repository.findByRange(from, to);
    }

    @Override
    public void delete(UUID id) {
        CalendarItem item = get(id);
        if (item == null) throw new IllegalArgumentException("Calendar item not found with id: " + id);

        Group group = item.getGroup();
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (!hasRole(user, group, GroupRole.OWNER, GroupRole.ADMIN)) {
            throw new IllegalArgumentException("Only admins/owners can delete calendar items");
        }
        repository.deleteById(id);
    }

    @Override
    public CalendarItem createForGroup(UUID groupId,
                                       String title,
                                       String description,
                                       Instant start,
                                       Instant end) {

        if (groupId == null) {
            throw new IllegalArgumentException("Group id cannot be null");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found with id: " + groupId));
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (!hasRole(user, group, GroupRole.OWNER, GroupRole.ADMIN)) {
            throw new IllegalArgumentException("Only admins/owners can create calendar items");
        }

        CalendarItem item = new CalendarItem(title, description, start, end);
        item.setGroup(group); // <-- hier koppel je 'm aan de groep

        return repository.save(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CalendarItem> findAllForGroup(UUID groupId) {
        if (groupId == null) throw new IllegalArgumentException("Group id cannot be null");
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);
        Group group = groupRepository.findById(groupId).orElse(null);

        // Iedereen die lid is van de groep mag de agenda zien
        if (groupMembershipRepository.findByUserAndGroup(user, group).isEmpty()) {
            throw new IllegalArgumentException("Only group members can view calendar items");
        }
        return repository.findForUserAndGroup(groupId, username);
    }
}