package nl.jensvanrozendaal.sharedlistsapimvp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads environment variables from .env file (if present) into Spring's environment.
 * This allows using .env files for local development without external dependencies.
 */
@Slf4j
public class DotenvConfig implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        try {
            Path envFile = Paths.get(".env");
            if (!Files.exists(envFile)) {
                // No .env file - silently continue (use system env vars or defaults)
                return;
            }

            Map<String, Object> envProperties = loadEnvFile(envFile);

            if (!envProperties.isEmpty()) {
                ConfigurableEnvironment environment = applicationContext.getEnvironment();
                environment.getPropertySources().addLast(new MapPropertySource("dotenvProperties", envProperties));
            }
        } catch (Exception e) {
            // Silently ignore if .env can't be loaded (production without .env file)
            log.warn("Could not load .env file: {}", e.getMessage());
        }
    }

    private Map<String, Object> loadEnvFile(Path envFile) throws IOException {
        Map<String, Object> properties = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(envFile.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Parse KEY=VALUE format
                int separatorIndex = line.indexOf('=');
                if (separatorIndex > 0) {
                    String key = line.substring(0, separatorIndex).trim();
                    String value = line.substring(separatorIndex + 1).trim();

                    // Remove surrounding quotes if present
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }

                    // Only add if not already set as system environment variable
                    if (System.getenv(key) == null) {
                        properties.put(key, value);
                    }
                }
            }
        }

        return properties;
    }
}

