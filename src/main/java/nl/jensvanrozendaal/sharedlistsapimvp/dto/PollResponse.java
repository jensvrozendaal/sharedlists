// src/main/java/nl/jensvanrozendaal/sharedlistsapimvp/dto/PollResponse.java
package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import lombok.Getter;
import lombok.Setter;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
public class PollResponse {
    private UUID id;
    private String title;
    private String description;
    private OffsetDateTime createdAt;
    private OffsetDateTime expiresAt;
    private UUID createdByUserId;
    private List<PollOptionResponse> options;
    private UUID userVoteOptionId; // <-- add this

    public static PollResponse from(Poll poll, PollVote userVote) {
        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setTitle(poll.getTitle());
        response.setDescription(poll.getDescription());
        response.setCreatedAt(poll.getCreatedAt());
        response.setExpiresAt(poll.getExpiresAt());
        response.setCreatedByUserId(poll.getCreatedBy().getId());
        response.setOptions(poll.getOptions().stream()
                .map(PollOptionResponse::from)
                .collect(Collectors.toList()));
        if (userVote != null) {
            response.setUserVoteOptionId(userVote.getOption().getId());
        }
        return response;
    }

    @Getter
    @Setter
    public static class PollOptionResponse {
        private UUID id;
        private String text;
        private int voteCount;

        public static PollOptionResponse from(nl.jensvanrozendaal.sharedlistsapimvp.domain.PollOption option) {
            PollOptionResponse response = new PollOptionResponse();
            response.setId(option.getId());
            response.setText(option.getText());
            response.setVoteCount(option.getVoteCount());
            return response;
        }
    }
}
