package nl.jensvanrozendaal.sharedlistsapimvp.service;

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

}
