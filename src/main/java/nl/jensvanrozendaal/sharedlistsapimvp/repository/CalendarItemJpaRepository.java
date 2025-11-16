package nl.jensvanrozendaal.sharedlistsapimvp.repository;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface CalendarItemJpaRepository extends JpaRepository<CalendarItem, UUID> {

    // Spring Data JPA genereert automatisch de query op basis van de method naam
    List<CalendarItem> findByTitleContainingIgnoreCase(String title);

    List<CalendarItem> findByDescriptionContainingIgnoreCase(String description);

    Optional<CalendarItem> findById(UUID id);

    // Query voor items die overlappen met het gegeven tijdsbereik

    @Query("SELECT c FROM CalendarItem c WHERE c.startAt <= :end AND c.endAt >= :start ORDER BY c.startAt")
    List<CalendarItem> findByRange(@Param("start") Instant start, @Param("end") Instant end);


    List<CalendarItem> findByGroupUsersContains(User user);

    // Alle items voor een specifieke groep én gebruiker
    @Query("""
           select c
           from CalendarItem c
           join c.group g
           join g.users u
           where g.id = :groupId
             and u.username = :username
           """)
    List<CalendarItem> findForUserAndGroup(@Param("groupId") UUID groupId,
                                           @Param("username") String username);
}
