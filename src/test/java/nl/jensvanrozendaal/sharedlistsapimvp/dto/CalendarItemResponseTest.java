package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarItemResponseTest {

    @Test
    void creates_response_with_all_fields() {
        UUID id = UUID.randomUUID();
        String title = "Test Event";
        String description = "Test Description";
        Instant startAt = Instant.now();
        Instant endAt = Instant.now().plusSeconds(3600);

        CalendarItemResponse response = new CalendarItemResponse(id, title, description, startAt, endAt);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.title()).isEqualTo(title);
        assertThat(response.description()).isEqualTo(description);
        assertThat(response.startAt()).isEqualTo(startAt);
        assertThat(response.endAt()).isEqualTo(endAt);
    }
}
