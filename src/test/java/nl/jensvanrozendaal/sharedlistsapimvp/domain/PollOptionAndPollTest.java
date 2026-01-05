package nl.jensvanrozendaal.sharedlistsapimvp.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PollOptionAndPollTest {

    @Test
    void voteCount_reflects_votes_list_size() {
        PollOption option = new PollOption("opt");
        assertThat(option.getVoteCount()).isEqualTo(0);
        // simulate votes
        PollVote v1 = new PollVote();
        PollVote v2 = new PollVote();
        option.getVotes().add(v1);
        option.getVotes().add(v2);
        assertThat(option.getVoteCount()).isEqualTo(2);
    }

    @Test
    void add_and_remove_option_sets_poll_reference() {
        Poll poll = new Poll();
        PollOption option = new PollOption("x");
        poll.addOption(option);
        assertThat(poll.getOptions()).contains(option);
        assertThat(option.getPoll()).isEqualTo(poll);

        poll.removeOption(option);
        assertThat(poll.getOptions()).doesNotContain(option);
        assertThat(option.getPoll()).isNull();
    }
}

