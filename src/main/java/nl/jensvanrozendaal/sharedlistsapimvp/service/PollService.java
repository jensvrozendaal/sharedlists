package nl.jensvanrozendaal.sharedlistsapimvp.service;

import lombok.extern.slf4j.Slf4j;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.*;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreatePollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PollService {

    private final PollRepository pollRepository;
    private final PollOptionRepository optionRepository;
    private final PollVoteRepository voteRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    public PollService(PollRepository pollRepository,
                       PollOptionRepository optionRepository,
                       PollVoteRepository voteRepository,
                       UserRepository userRepository,
                       GroupRepository groupRepository) {
        this.pollRepository = pollRepository;
        this.optionRepository = optionRepository;
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
    }

    @Transactional
    public Poll createPoll(UUID groupId, String username, CreatePollRequest req) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        User creator = userRepository.findByUsername(username)
                .orElseThrow();

        Poll poll = new Poll();
        poll.setTitle(req.getTitle());
        poll.setDescription(req.getDescription());
        poll.setExpiresAt(req.getExpiresAt());
        poll.setGroup(group);
        poll.setCreatedBy(creator);

        if (req.getOptions() != null && !req.getOptions().isEmpty()) {
            req.getOptions().forEach(optText -> {
                PollOption opt = new PollOption(optText);
                poll.addOption(opt);
            });
        }

        return pollRepository.save(poll);
    }

    @Transactional(readOnly = true)
    public PollVote getUserVote(UUID pollId, String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) log.warn("User not found: {}", username);
        if (user == null) return null;
        return voteRepository.findByPollIdAndUserId(pollId, user.getId()).orElse(null);
    }


    @Transactional(readOnly = true)
    public Poll getPollById(UUID pollId) {
        return pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));
    }

    @Transactional(readOnly = true)
    public List<Poll> getPollsByGroup(UUID groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return pollRepository.findByGroupOrderByCreatedAtDesc(group);
    }

    @Transactional
    public void vote(UUID pollId, UUID optionId, String username) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll not found"));

        User user = userRepository.findByUsername(username)
                .orElseThrow();

        PollOption option = optionRepository.findByIdAndPollId(optionId, pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Option not found for this poll"));

        // Check for existing vote
        PollVote existingVote = voteRepository.findByPollIdAndUserId(pollId, user.getId()).orElse(null);
        if (existingVote != null) {
            // Remove from old option
            existingVote.getOption().getVotes().remove(existingVote);
            // Update to new option
            existingVote.setOption(option);
            option.getVotes().add(existingVote);
            voteRepository.save(existingVote);
        } else {
            PollVote vote = new PollVote(poll, option, user);
            voteRepository.save(vote);
            option.getVotes().add(vote);
        }
    }
}
