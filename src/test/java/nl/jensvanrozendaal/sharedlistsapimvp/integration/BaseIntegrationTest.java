package nl.jensvanrozendaal.sharedlistsapimvp.integration;

import nl.jensvanrozendaal.sharedlistsapimvp.auth.JwtUtil;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base class for integration tests.
 * <p>
 * Use profile "local" for H2 in-memory database (default for local development).
 * Use profile "integration" for real PostgreSQL database (CI/CD pipeline).
 * <p>
 * To run locally: ./gradlew test -Dspring.profiles.active=local
 * To run in pipeline: ./gradlew test -Dspring.profiles.active=integration
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("${INTEGRATION_TEST_PROFILE:local}")
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected JwtUtil jwtUtil;

    /**
     * Creates a test user and returns a valid JWT token for authentication.
     */
    protected String createUserAndGetToken(String username, String password) {
        // Check if user already exists
        if (!userRepository.existsByUsername(username)) {
            User user = new User(null, username, passwordEncoder.encode(password), "ROLE_USER");
            userRepository.save(user);
        }
        return jwtUtil.generateToken(username);
    }

    /**
     * Creates an admin user and returns a valid JWT token.
     */
    protected String createAdminAndGetToken(String username, String password) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User(null, username, passwordEncoder.encode(password), "ROLE_ADMIN");
            userRepository.save(user);
        }
        return jwtUtil.generateToken(username);
    }

    /**
     * Returns the Authorization header value with Bearer token.
     */
    protected String bearerToken(String token) {
        return "Bearer " + token;
    }
}

