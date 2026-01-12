package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for sending a chat message.
 */
public record SendMessageRequest(
        @NotBlank(message = "Bericht mag niet leeg zijn")
        @Size(max = 2000, message = "Bericht mag maximaal 2000 tekens bevatten")
        String content
) {
}

