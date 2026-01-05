package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.Poll;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollOption;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.PollVote;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PollResponseTest {

    @Test
    void from_maps_all_fields_and_user_vote() {
        Poll poll = new Poll();
        UUID pollId = UUID.randomUUID();
        poll.setId(pollId);
        poll.setTitle("Title");
        poll.setDescription("Desc");
        poll.setCreatedAt(OffsetDateTime.now());
        poll.setExpiresAt(OffsetDateTime.now().plusDays(1));

        User creator = new User();
        UUID userId = UUID.randomUUID();
        creator.setId(userId);
        poll.setCreatedBy(creator);

        PollOption option1 = new PollOption("opt1");
        PollOption option2 = new PollOption("opt2");
        option1.setId(UUID.randomUUID());
        option2.setId(UUID.randomUUID());
        poll.addOption(option1);
        poll.addOption(option2);

        // userVote set to option2
        User voter = new User();
        voter.setId(UUID.randomUUID());
        PollVote vote = new PollVote(poll, option2, voter);

        PollResponse resp = PollResponse.from(poll, vote);

        assertThat(resp).isNotNull();
        assertThat(resp.getId()).isEqualTo(pollId);
        assertThat(resp.getTitle()).isEqualTo("Title");
        assertThat(resp.getDescription()).isEqualTo("Desc");
        assertThat(resp.getCreatedByUserId()).isEqualTo(userId);
        assertThat(resp.getOptions()).hasSize(2);
        assertThat(resp.getUserVoteOptionId()).isEqualTo(option2.getId());
    }

    @Test
    void from_handles_null_userVote() {
        Poll poll = new Poll();
        poll.setId(UUID.randomUUID());
        poll.setTitle("T");
        poll.setDescription("D");
        User u = new User();
        u.setId(UUID.randomUUID());
        poll.setCreatedBy(u);
        PollOption option = new PollOption("o");
        option.setId(UUID.randomUUID());
        poll.addOption(option);

        PollResponse resp = PollResponse.from(poll, null);
        assertThat(resp.getUserVoteOptionId()).isNull();
    }
}

