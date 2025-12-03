package nl.jensvanrozendaal.sharedlistsapimvp.dto;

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