package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class CalendarPollOptionRequest {
    private String text;
    private Instant startDateTime;
    private Instant endDateTime;
}

