package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for sending a chat message.
 * Accepts both "content" and "message" as field names for compatibility.
 */
public record SendMessageRequest(
        @NotBlank(message = "Bericht mag niet leeg zijn")
        @Size(max = 2000, message = "Bericht mag maximaal 2000 tekens bevatten")
        @JsonAlias("message")
        String content
) {
}

