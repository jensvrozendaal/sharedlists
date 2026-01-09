package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PollTest {

    @Test
    void poll_shouldBeCreatedWithProperties() {
        // Arrange
        UUID id = UUID.randomUUID();
        String title = "Test Poll";
        String description = "Test Description";
        OffsetDateTime createdAt = OffsetDateTime.now();

        // Act
        Poll poll = new Poll();
        poll.setId(id);
        poll.setTitle(title);
        poll.setDescription(description);
        poll.setCreatedAt(createdAt);

        // Assert
        assertThat(poll.getId()).isEqualTo(id);
        assertThat(poll.getTitle()).isEqualTo(title);
        assertThat(poll.getDescription()).isEqualTo(description);
        assertThat(poll.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void poll_shouldManageOptions() {
        // Arrange
        Poll poll = new Poll();
        poll.setOptions(new ArrayList<>());

        PollOption option1 = new PollOption("Option 1");
        option1.setId(UUID.randomUUID());

        PollOption option2 = new PollOption("Option 2");
        option2.setId(UUID.randomUUID());

        // Act
        poll.addOption(option1);
        poll.addOption(option2);

        // Assert
        assertThat(poll.getOptions()).hasSize(2);
        assertThat(option1.getPoll()).isEqualTo(poll);
        assertThat(option2.getPoll()).isEqualTo(poll);
    }

    @Test
    void poll_shouldHaveCreatedByUser() {
        // Arrange
        Poll poll = new Poll();
        User creator = new User();
        creator.setId(UUID.randomUUID());
        creator.setUsername("creator");

        // Act
        poll.setCreatedBy(creator);

        // Assert
        assertThat(poll.getCreatedBy()).isEqualTo(creator);
    }

    @Test
    void poll_shouldHaveGroup() {
        // Arrange
        Poll poll = new Poll();
        Group group = new Group();
        group.setId(UUID.randomUUID());
        group.setName("Test Group");

        // Act
        poll.setGroup(group);

        // Assert
        assertThat(poll.getGroup()).isEqualTo(group);
    }

    @Test
    void poll_shouldSupportExpiresAt() {
        // Arrange
        Poll poll = new Poll();
        OffsetDateTime expiresAt = OffsetDateTime.now().plusDays(1);

        // Act
        poll.setExpiresAt(expiresAt);

        // Assert
        assertThat(poll.getExpiresAt()).isEqualTo(expiresAt);
    }

    @Test
    void poll_shouldAllowNullExpiresAt() {
        // Arrange
        Poll poll = new Poll();

        // Act
        poll.setExpiresAt(null);

        // Assert
        assertThat(poll.getExpiresAt()).isNull();
    }
}

