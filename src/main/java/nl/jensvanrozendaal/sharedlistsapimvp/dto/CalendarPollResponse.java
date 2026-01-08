package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.CalendarPoll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
public class CalendarPollResponse {
    private UUID id;
    private String title;
    private String description;
    private String calendarDescription;
    private OffsetDateTime createdAt;
    private OffsetDateTime expiresAt;
    private UUID createdByUserId;
    private List<CalendarPollOptionResponse> options;
    private UUID userVoteOptionId;
    private boolean convertedToCalendar;
    private UUID calendarItemId;

    public static CalendarPollResponse from(CalendarPoll poll, PollVote userVote) {
        CalendarPollResponse response = new CalendarPollResponse();
        response.setId(poll.getId());
        response.setTitle(poll.getTitle());
        response.setDescription(poll.getDescription());
        response.setCalendarDescription(poll.getCalendarDescription());
        response.setCreatedAt(poll.getCreatedAt());
        response.setExpiresAt(poll.getExpiresAt());
        response.setCreatedByUserId(poll.getCreatedBy().getId());
        response.setOptions(poll.getOptions().stream()
                .map(CalendarPollOptionResponse::from)
                .collect(Collectors.toList()));
        if (userVote != null) {
            response.setUserVoteOptionId(userVote.getOption().getId());
        }
        response.setConvertedToCalendar(poll.isConvertedToCalendar());
        response.setCalendarItemId(poll.getCalendarItemId());
        return response;
    }

    @Getter
    @Setter
    public static class CalendarPollOptionResponse {
        private UUID id;
        private String text;
        private int voteCount;
        private Instant startDateTime;
        private Instant endDateTime;

        public static CalendarPollOptionResponse from(nl.jensvanrozendaal.sharedlistsapimvp.domain.PollOption option) {
            CalendarPollOptionResponse response = new CalendarPollOptionResponse();
            response.setId(option.getId());
            response.setText(option.getText());
            response.setVoteCount(option.getVoteCount());
            response.setStartDateTime(option.getStartDateTime());
            response.setEndDateTime(option.getEndDateTime());
            return response;
        }
    }
}

