package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UpdatePollRequestTest {

    @Test
    void sets_and_gets_all_fields() {
        UpdatePollRequest request = new UpdatePollRequest();
        
        String title = "Updated Poll";
        String description = "Updated Description";
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(7);

        request.setTitle(title);
        request.setDescription(description);
        request.setExpiresAt(expiresAt);

        assertThat(request.getTitle()).isEqualTo(title);
        assertThat(request.getDescription()).isEqualTo(description);
        assertThat(request.getExpiresAt()).isEqualTo(expiresAt);
    }
}
