package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * A special type of poll where each option represents a potential calendar item with a date/time.
 * The winning option (or a manually selected one) can be converted to a CalendarItem.
 */
@Setter
@Getter
@Entity
@Table(name = "calendar_polls")
@DiscriminatorValue("CALENDAR_POLL")
public class CalendarPoll extends Poll {

    @Column(name = "calendar_description", columnDefinition = "TEXT")
    private String calendarDescription;

    @Column(name = "converted_to_calendar")
    private boolean convertedToCalendar = false;

    @Column(name = "calendar_item_id")
    private UUID calendarItemId;

    public CalendarPoll() {
        super();
    }
}

