package nl.jensvanrozendaal.sharedlistsapimvp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebCorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173", "http://localhost:5174", "http://localhost:63342", "192.168.10.5:80", "http://devserver:80", "http://devserver", "http://192.168.10.5", "http://87.106.98.165:200", "http://panel.jensvanrozendaal.nl:200", "http://jensvanrozendaal.nl:200")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                // Zet op true als je cookies/Authorization headers gebruikt vanaf je frontend:
                .allowCredentials(true)
                .maxAge(3600);
    }
}
