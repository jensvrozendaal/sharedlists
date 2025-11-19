package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto;

import java.time.Instant;
import java.util.UUID;

public record CalendarItemResponse(
        UUID id,
        String title,
        String description,
        Instant startAt,
        Instant endAt
) {
}