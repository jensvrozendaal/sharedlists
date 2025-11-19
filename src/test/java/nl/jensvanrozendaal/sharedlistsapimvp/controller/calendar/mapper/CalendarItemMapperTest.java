package nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.mapper;

import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.controller.calendar.dto.CalendarItemResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarItem;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarItemMapperTest {

    @Test
    void toDomain_mapsAllFields() {
        CalendarItemRequest req = new CalendarItemRequest(
                "Title", "Desc",
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2024-01-01T01:00:00Z")
        );
        CalendarItem item = CalendarItemMapper.toDomain(req);
        assertThat(item.getTitle()).isEqualTo("Title");
        assertThat(item.getDescription()).isEqualTo("Desc");
        assertThat(item.getStartAt()).isEqualTo(Instant.parse("2024-01-01T00:00:00Z"));
        assertThat(item.getEndAt()).isEqualTo(Instant.parse("2024-01-01T01:00:00Z"));
    }

    @Test
    void toResponse_mapsAllFields() {
        CalendarItem item = new CalendarItem("Title", "Desc",
                Instant.parse("2024-01-01T00:00:00Z"),
                Instant.parse("2024-01-01T01:00:00Z"));
        UUID id = UUID.randomUUID();
        item.setId(id);
        CalendarItemResponse resp = CalendarItemMapper.toResponse(item);
        assertThat(resp.id()).isEqualTo(id);
        assertThat(resp.title()).isEqualTo("Title");
        assertThat(resp.description()).isEqualTo("Desc");
        assertThat(resp.startAt()).isEqualTo(Instant.parse("2024-01-01T00:00:00Z"));
        assertThat(resp.endAt()).isEqualTo(Instant.parse("2024-01-01T01:00:00Z"));
    }
}
