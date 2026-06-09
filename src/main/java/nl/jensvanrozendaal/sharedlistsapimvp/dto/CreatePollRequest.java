package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
public class CreatePollRequest {
    @NotBlank(message = "Poll title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @Future(message = "Expiration date must be in the future")
    private OffsetDateTime expiresAt;

    @NotEmpty(message = "At least one option is required")
    @Size(min = 2, max = 10, message = "Poll must have between 2 and 10 options")
    private List<@NotBlank(message = "Option cannot be blank") @Size(max = 200, message = "Option cannot exceed 200 characters") String> options;
}
