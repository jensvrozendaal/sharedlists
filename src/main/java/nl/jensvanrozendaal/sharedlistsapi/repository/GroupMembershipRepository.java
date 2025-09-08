package nl.jensvanrozendaal.sharedlistsapi.repository;

import nl.jensvanrozendaal.sharedlistsapi.domain.Group;
import nl.jensvanrozendaal.sharedlistsapi.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapi.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, Long> {
    Optional<GroupMembership> findByGroupAndUser(Group group, User user);
}
