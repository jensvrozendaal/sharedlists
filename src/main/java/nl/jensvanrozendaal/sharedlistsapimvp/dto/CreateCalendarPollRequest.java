package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
public class CreateCalendarPollRequest {
    private String title;
    private String description;
    private String calendarDescription; // Description for when converted to calendar item
    private OffsetDateTime expiresAt;
    private List<CalendarPollOptionRequest> options;
}

