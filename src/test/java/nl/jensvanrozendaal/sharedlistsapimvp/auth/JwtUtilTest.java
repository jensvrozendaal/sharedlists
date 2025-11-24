package nl.jensvanrozendaal.sharedlistsapimvp.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        set(jwtUtil, "jwtSecret", "0123456789ABCDEF0123456789ABCDEF"); // 32+ chars for HS256
        set(jwtUtil, "jwtExpirationMs", 60000); // 1 minute
        // call @PostConstruct init
        var m = JwtUtil.class.getDeclaredMethod("init");
        m.setAccessible(true);
        m.invoke(jwtUtil);
    }

    @Test
    void generate_and_validate_token_and_extract_username() {
        String token = jwtUtil.generateToken("alice");
        assertThat(token).isNotBlank();
        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("alice");
    }

    private static void set(Object target, String field, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(field);
        f.setAccessible(true);
        f.set(target, value);
    }
}
