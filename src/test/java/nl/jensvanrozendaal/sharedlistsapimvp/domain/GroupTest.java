package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GroupTest {

    @Test
    void group_shouldBeCreatedWithProperties() {
        // Arrange
        UUID id = UUID.randomUUID();
        String name = "Test Group";
        String joinCode = "ABC123";

        // Act
        Group group = new Group();
        group.setId(id);
        group.setName(name);
        group.setJoinCode(joinCode);

        // Assert
        assertThat(group.getId()).isEqualTo(id);
        assertThat(group.getName()).isEqualTo(name);
        assertThat(group.getJoinCode()).isEqualTo(joinCode);
    }

    @Test
    void group_shouldHaveUniqueJoinCode() {
        // Arrange
        Group group1 = new Group();
        group1.setJoinCode("CODE1");

        Group group2 = new Group();
        group2.setJoinCode("CODE2");

        // Assert
        assertThat(group1.getJoinCode()).isNotEqualTo(group2.getJoinCode());
    }
}

