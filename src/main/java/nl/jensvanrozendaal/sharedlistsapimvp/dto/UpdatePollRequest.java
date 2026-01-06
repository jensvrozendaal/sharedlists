package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class UpdatePollRequest {
    private String title;
    private String description;
    private OffsetDateTime expiresAt;
}

