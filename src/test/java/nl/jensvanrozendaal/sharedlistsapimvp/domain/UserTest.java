package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void user_shouldBeCreatedWithProperties() {
        // Arrange
        UUID id = UUID.randomUUID();
        String username = "testuser";
        String password = "hashed_password";
        String role = "USER";

        // Act
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);

        // Assert
        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getUsername()).isEqualTo(username);
        assertThat(user.getPassword()).isEqualTo(password);
        assertThat(user.getRole()).isEqualTo(role);
    }


    @Test
    void user_shouldHaveUniqueUsername() {
        // Arrange
        User user1 = new User();
        user1.setUsername("user1");

        User user2 = new User();
        user2.setUsername("user2");

        // Assert
        assertThat(user1.getUsername()).isNotEqualTo(user2.getUsername());
    }

    @Test
    void user_shouldStoreHashedPassword() {
        // Arrange
        User user = new User();
        String hashedPassword = "$2a$10$abcdefghijklmnopqrstuvwxyz";

        // Act
        user.setPassword(hashedPassword);

        // Assert
        assertThat(user.getPassword()).isEqualTo(hashedPassword);
        assertThat(user.getPassword()).startsWith("$2a$");
    }
}

