package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GroupRepository extends JpaRepository<Group, UUID> {

    Optional<Group> findByJoinCode(String joinCode);

    boolean existsByJoinCode(String joinCode);
}