package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
public class CreatePollRequest {
    private String title;
    private String description;
    private OffsetDateTime expiresAt;
    private List<String> options;
}
