package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PollVoteRepository extends JpaRepository<PollVote, UUID> {
    Optional<PollVote> findByPollIdAndUserId(UUID pollId, UUID userId);
}
