package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CalendarItemJpaRepositoryTest {

    @Autowired
    private CalendarItemJpaRepository calendarRepo;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private UserRepository userRepository;

    @Test
    void findByRange_returnsOverlapping() {
        Instant t0 = Instant.parse("2024-01-01T00:00:00Z");
        Instant t1 = Instant.parse("2024-01-02T00:00:00Z");
        Instant t2 = Instant.parse("2024-01-03T00:00:00Z");
        Instant t3 = Instant.parse("2024-01-04T00:00:00Z");

        CalendarItem a = new CalendarItem("A", null, t0, t2);
        CalendarItem b = new CalendarItem("B", null, t1, t3);
        CalendarItem c = new CalendarItem("C", null, t3, t3.plusSeconds(3600));
        calendarRepo.saveAll(List.of(a, b, c));

        List<CalendarItem> res = calendarRepo.findByRange(t1, t2);
        assertThat(res).extracting(CalendarItem::getTitle).containsExactly("A", "B");
    }

    @Test
    void findByGroupUsersContains_and_findForUserAndGroup() {
        // create user
        User u = new User(null, "alice", "pw", "ROLE_USER");
        u = userRepository.save(u);

        // create another user
        User v = new User(null, "bob", "pw", "ROLE_USER");
        v = userRepository.save(v);

        // create group with u as member
        Group g = new Group();
        g.setName("G");
        g.setJoinCode("code123");
        g.getUsers().add(u);
        g = groupRepository.save(g);

        // calendar item linked to group
        CalendarItem item = new CalendarItem("Title", null,
                Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-01T01:00:00Z"));
        item.setGroup(g);
        calendarRepo.save(item);

        // user-based query
        List<CalendarItem> forU = calendarRepo.findByGroupUsersContains(u);
        assertThat(forU).hasSize(1);

        // custom query for user+group
        List<CalendarItem> forUserAndGroup = calendarRepo.findForUserAndGroup(g.getId(), u.getUsername());
        assertThat(forUserAndGroup).hasSize(1);

        // bob isn't in group
        List<CalendarItem> forBob = calendarRepo.findForUserAndGroup(g.getId(), v.getUsername());
        assertThat(forBob).isEmpty();
    }
}
