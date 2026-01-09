package nl.jensvanrozendaal.sharedlistsapimvp.service;

import lombok.extern.slf4j.Slf4j;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.*;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreatePollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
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
    private final GroupMembershipRepository groupMembershipRepository;
    private PollService self;

    public PollService(PollRepository pollRepository,
                       PollOptionRepository optionRepository,
                       PollVoteRepository voteRepository,
                       UserRepository userRepository,
                       GroupRepository groupRepository,
                       GroupMembershipRepository groupMembershipRepository) {
        this.pollRepository = pollRepository;
        this.optionRepository = optionRepository;
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.groupMembershipRepository = groupMembershipRepository;
    }

    @Autowired
    public void setSelf(@Lazy PollService self) {
        this.self = self;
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
            // If already voted for the same option, nothing to do
            if (existingVote.getOption() != null && option.getId().equals(existingVote.getOption().getId())) {
                return;
            }

            // Remove existing vote from its option's collection
            if (existingVote.getOption() != null) {
                existingVote.getOption().getVotes().remove(existingVote);
            }
            // Delete the old vote entity to avoid orphanRemoval/cascade issues
            voteRepository.delete(existingVote);
            // Force the delete to be executed immediately so the DB unique constraint is free
            // before we try to insert a new vote for the same (poll_id, user_id)
            voteRepository.flush();

            // Create and save a fresh vote for the new option
            PollVote newVote = new PollVote(poll, option, user);
            voteRepository.save(newVote);
            option.getVotes().add(newVote);
        } else {
            PollVote vote = new PollVote(poll, option, user);
            voteRepository.save(vote);
            option.getVotes().add(vote);
        }
    }

    @Transactional
    public Poll updatePoll(UUID pollId, String username, CreatePollRequest req) {
        Poll poll = self.getPollById(pollId);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Check permissions
        if (!hasAdminOrOwnerRole(user, poll.getGroup())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins or owners can update polls");
        }

        poll.setTitle(req.getTitle());
        poll.setDescription(req.getDescription());
        poll.setExpiresAt(req.getExpiresAt());

        return pollRepository.save(poll);
    }

    private boolean hasAdminOrOwnerRole(User user, Group group) {
        if (user == null || group == null) return false;
        return groupMembershipRepository.findByUserAndGroup(user, group)
                .map(m -> m.getRole() == GroupRole.ADMIN || m.getRole() == GroupRole.OWNER)
                .orElse(false);
    }
}
