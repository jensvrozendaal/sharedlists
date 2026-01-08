package nl.jensvanrozendaal.sharedlistsapimvp.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CalendarService {
    CalendarItem get(UUID id);

    CalendarItem create(String title, String description, Instant start, Instant end);

    CalendarItem update(UUID id, String title, String description, Instant start, Instant end);

    List<CalendarItem> findAll();

    List<CalendarItem> findInRange(Instant from, Instant to);

    void delete(UUID id);

    CalendarItem createForGroup(UUID groupId,
                                @NotBlank String title,
                                @NotBlank String description,
                                @NotNull Instant instant,
                                @NotNull Instant instant1);

    // Nieuwe methode: alle items voor een groep
    List<CalendarItem> findAllForGroup(UUID groupId);

    CalendarItem updateForGroup(UUID itemId,
                                UUID groupId,
                                String username,
                                @NotBlank String title,
                                @NotBlank String description,
                                @NotNull Instant startAt,
                                @NotNull Instant endAt);
}
