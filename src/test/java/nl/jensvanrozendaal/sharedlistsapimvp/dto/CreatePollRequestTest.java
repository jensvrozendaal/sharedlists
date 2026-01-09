package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CreatePollRequestTest {

    @Test
    void createPollRequest_shouldStoreAllProperties() {
        // Arrange
        CreatePollRequest request = new CreatePollRequest();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(1);

        // Act
        request.setTitle("Test Poll");
        request.setDescription("Test Description");
        request.setExpiresAt(expiresAt);
        request.setOptions(List.of("Option 1", "Option 2"));

        // Assert
        assertThat(request.getTitle()).isEqualTo("Test Poll");
        assertThat(request.getDescription()).isEqualTo("Test Description");
        assertThat(request.getExpiresAt()).isEqualTo(expiresAt);
        assertThat(request.getOptions()).hasSize(2);
    }

    @Test
    void createPollRequest_shouldAllowNullExpiresAt() {
        // Arrange
        CreatePollRequest request = new CreatePollRequest();

        // Act
        request.setExpiresAt(null);

        // Assert
        assertThat(request.getExpiresAt()).isNull();
    }

    @Test
    void createPollRequest_shouldAllowEmptyOptions() {
        // Arrange
        CreatePollRequest request = new CreatePollRequest();

        // Act
        request.setOptions(List.of());

        // Assert
        assertThat(request.getOptions()).isEmpty();
    }

    @Test
    void createPollRequest_shouldAllowNullDescription() {
        // Arrange
        CreatePollRequest request = new CreatePollRequest();

        // Act
        request.setDescription(null);

        // Assert
        assertThat(request.getDescription()).isNull();
    }
}

