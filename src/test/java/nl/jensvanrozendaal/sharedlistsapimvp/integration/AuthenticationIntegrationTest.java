package nl.jensvanrozendaal.sharedlistsapimvp.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Authentication Integration Tests")
class AuthenticationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    private String uniqueUsername;

    @BeforeEach
    void setUp() {
        // Generate unique username for each test to avoid conflicts
        uniqueUsername = "testuser_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @DisplayName("Should register a new user successfully")
    void shouldRegisterNewUser() throws Exception {
        User newUser = new User(null, uniqueUsername, "password123", "ROLE_USER");

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully!"));

        // Verify user was created in database
        assertThat(userRepository.existsByUsername(uniqueUsername)).isTrue();
    }

    @Test
    @DisplayName("Should reject duplicate username registration")
    void shouldRejectDuplicateUsername() throws Exception {
        // First, create the user
        User existingUser = new User(null, uniqueUsername, passwordEncoder.encode("password123"), "ROLE_USER");
        userRepository.save(existingUser);

        // Try to register again with the same username
        User duplicateUser = new User(null, uniqueUsername, "differentpassword", "ROLE_USER");

        mockMvc.perform(post("/api/v1/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUser)))
                .andExpect(status().isOk())
                .andExpect(content().string("Username is already taken!"));
    }

    @Test
    @DisplayName("Should authenticate user and return JWT token")
    void shouldAuthenticateUserAndReturnToken() throws Exception {
        // First register the user
        String password = "password123";
        User newUser = new User(null, uniqueUsername, passwordEncoder.encode(password), "ROLE_USER");
        userRepository.save(newUser);

        // Login request with plain password
        User loginRequest = new User(null, uniqueUsername, password, null);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String token = result.getResponse().getContentAsString();

        // Verify it's a valid JWT token (basic structure check)
        assertThat(token).isNotBlank();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts separated by dots
    }

    @Test
    @DisplayName("Should reject authentication with wrong password")
    void shouldRejectAuthenticationWithWrongPassword() throws Exception {
        // First register the user
        User newUser = new User(null, uniqueUsername, passwordEncoder.encode("correctpassword"), "ROLE_USER");
        userRepository.save(newUser);

        // Try to login with wrong password
        User loginRequest = new User(null, uniqueUsername, "wrongpassword", null);

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should reject authentication for non-existent user")
    void shouldRejectAuthenticationForNonExistentUser() throws Exception {
        User loginRequest = new User(null, "nonexistent_user_xyz", "password123", null);

        mockMvc.perform(post("/api/v1/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
}

