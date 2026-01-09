package nl.jensvanrozendaal.sharedlistsapimvp.service;

import lombok.extern.slf4j.Slf4j;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.*;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.CreateCalendarPollRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class CalendarPollService {

    private final CalendarPollRepository calendarPollRepository;
    private final PollOptionRepository optionRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final CalendarItemJpaRepository calendarItemRepository;
    private final GroupMembershipRepository groupMembershipRepository;
    private CalendarPollService self;

    public CalendarPollService(CalendarPollRepository calendarPollRepository,
                               PollOptionRepository optionRepository,
                               UserRepository userRepository,
                               GroupRepository groupRepository,
                               CalendarItemJpaRepository calendarItemRepository,
                               GroupMembershipRepository groupMembershipRepository) {
        this.calendarPollRepository = calendarPollRepository;
        this.optionRepository = optionRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.calendarItemRepository = calendarItemRepository;
        this.groupMembershipRepository = groupMembershipRepository;
    }

    @Autowired
    public void setSelf(@Lazy CalendarPollService self) {
        this.self = self;
    }

    @Transactional
    public CalendarPoll createCalendarPoll(UUID groupId, String username, CreateCalendarPollRequest req) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        CalendarPoll poll = new CalendarPoll();
        poll.setTitle(req.getTitle());
        poll.setDescription(req.getDescription());
        poll.setCalendarDescription(req.getCalendarDescription());
        poll.setExpiresAt(req.getExpiresAt());
        poll.setGroup(group);
        poll.setCreatedBy(creator);

        if (req.getOptions() != null && !req.getOptions().isEmpty()) {
            req.getOptions().forEach(optReq -> {
                PollOption opt = new PollOption(optReq.getText(), optReq.getStartDateTime(), optReq.getEndDateTime());
                poll.addOption(opt);
            });
        }

        return calendarPollRepository.save(poll);
    }

    @Transactional(readOnly = true)
    public CalendarPoll getCalendarPollById(UUID pollId) {
        return calendarPollRepository.findById(pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Calendar poll not found"));
    }

    @Transactional(readOnly = true)
    public List<CalendarPoll> getCalendarPollsByGroup(UUID groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return calendarPollRepository.findByGroupOrderByCreatedAtDesc(group);
    }

    /**
     * Convert the winning option (most votes) of a calendar poll to a calendar item
     */
    @Transactional
    public CalendarItem convertToCalendarItem(UUID pollId, String username) {
        CalendarPoll poll = self.getCalendarPollById(pollId);

        // Check if already converted
        if (poll.isConvertedToCalendar()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll already converted to calendar item");
        }

        // Find option with most votes
        PollOption winningOption = poll.getOptions().stream()
                .max(Comparator.comparingInt(PollOption::getVoteCount))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No options available"));

        return convertOptionToCalendarItem(poll, winningOption);
    }

    /**
     * Convert a specific option from a calendar poll to a calendar item
     */
    @Transactional
    public CalendarItem convertOptionToCalendarItem(UUID pollId, UUID optionId, String username) {
        CalendarPoll poll = self.getCalendarPollById(pollId);

        // Check if already converted
        if (poll.isConvertedToCalendar()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poll already converted to calendar item");
        }

        PollOption option = optionRepository.findByIdAndPollId(optionId, pollId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Option not found for this poll"));

        return convertOptionToCalendarItem(poll, option);
    }

    private CalendarItem convertOptionToCalendarItem(CalendarPoll poll, PollOption option) {
        if (option.getStartDateTime() == null || option.getEndDateTime() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Option does not have valid date/time");
        }

        CalendarItem item = new CalendarItem();
        item.setTitle(poll.getTitle());
        item.setDescription(poll.getCalendarDescription() != null ? poll.getCalendarDescription() : poll.getDescription());
        item.setStartAt(option.getStartDateTime());
        item.setEndAt(option.getEndDateTime());
        item.setGroup(poll.getGroup());

        CalendarItem savedItem = calendarItemRepository.save(item);

        // Mark poll as converted
        poll.setConvertedToCalendar(true);
        poll.setCalendarItemId(savedItem.getId());
        calendarPollRepository.save(poll);

        return savedItem;
    }

    /**
     * Update a calendar poll (only admin/owner can do this)
     */
    @Transactional
    public CalendarPoll updateCalendarPoll(UUID pollId, String username, CreateCalendarPollRequest req) {
        CalendarPoll poll = self.getCalendarPollById(pollId);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Check permissions
        if (!hasAdminOrOwnerRole(user, poll.getGroup())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admins or owners can update polls");
        }

        poll.setTitle(req.getTitle());
        poll.setDescription(req.getDescription());
        poll.setCalendarDescription(req.getCalendarDescription());
        poll.setExpiresAt(req.getExpiresAt());

        return calendarPollRepository.save(poll);
    }

    private boolean hasAdminOrOwnerRole(User user, Group group) {
        if (user == null || group == null) return false;
        return groupMembershipRepository.findByUserAndGroup(user, group)
                .map(m -> m.getRole() == GroupRole.ADMIN || m.getRole() == GroupRole.OWNER)
                .orElse(false);
    }
}

