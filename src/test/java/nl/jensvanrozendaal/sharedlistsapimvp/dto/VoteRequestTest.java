package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class VoteRequestTest {

    @Test
    void voteRequest_shouldStoreOptionId() {
        // Arrange
        VoteRequest request = new VoteRequest();
        UUID optionId = UUID.randomUUID();

        // Act
        request.setOptionId(optionId);

        // Assert
        assertThat(request.getOptionId()).isEqualTo(optionId);
    }

    @Test
    void voteRequest_shouldHaveGetterAndSetter() {
        // Arrange
        VoteRequest request = new VoteRequest();
        UUID optionId = UUID.randomUUID();

        // Act
        request.setOptionId(optionId);
        UUID result = request.getOptionId();

        // Assert
        assertThat(result).isEqualTo(optionId);
    }
}

