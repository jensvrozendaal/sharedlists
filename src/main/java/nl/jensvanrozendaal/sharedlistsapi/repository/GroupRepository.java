package nl.jensvanrozendaal.sharedlistsapi.repository;

import nl.jensvanrozendaal.sharedlistsapi.domain.Group;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<Group, Long> {
}
