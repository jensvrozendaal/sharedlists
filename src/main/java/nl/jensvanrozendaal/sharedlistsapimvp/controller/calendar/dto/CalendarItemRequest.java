package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CalendarItemRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Instant startAt,
        @NotNull Instant endAt
) {
}
