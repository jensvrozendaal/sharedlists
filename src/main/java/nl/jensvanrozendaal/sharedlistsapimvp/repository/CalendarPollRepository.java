package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarPoll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CalendarPollRepository extends JpaRepository<CalendarPoll, UUID> {
    List<CalendarPoll> findByGroupOrderByCreatedAtDesc(Group group);
}

