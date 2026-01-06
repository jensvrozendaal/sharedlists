package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PollVoteTest {

    @Test
    void constructor_and_getters_setters_work() {
        Poll poll = new Poll();
        PollOption option = new PollOption("o");
        User user = new User();
        UUID uid = UUID.randomUUID();
        user.setId(uid);

        PollVote vote = new PollVote(poll, option, user);
        assertThat(vote.getPoll()).isEqualTo(poll);
        assertThat(vote.getOption()).isEqualTo(option);
        assertThat(vote.getUser()).isEqualTo(user);

        OffsetDateTime now = OffsetDateTime.now();
        vote.setVotedAt(now);
        assertThat(vote.getVotedAt()).isEqualTo(now);

        UUID id = UUID.randomUUID();
        vote.setId(id);
        assertThat(vote.getId()).isEqualTo(id);
    }
}

