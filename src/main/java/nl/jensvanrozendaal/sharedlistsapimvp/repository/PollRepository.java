package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PollRepository extends JpaRepository<Poll, UUID> {
    List<Poll> findByGroupOrderByCreatedAtDesc(Group group);
}
