package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, UUID> {
    Optional<GroupMembership> findByUserAndGroup(User user, Group group);
    List<GroupMembership> findByGroup(Group group);
    List<GroupMembership> findByUser(User user);
}

