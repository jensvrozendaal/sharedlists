package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.ChatMessage;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.ChatMessageResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.ChatMessageRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final GroupRepository groupRepository;
    private final GroupMembershipRepository groupMembershipRepository;

    public ChatServiceImpl(ChatMessageRepository chatMessageRepository,
                           GroupRepository groupRepository,
                           GroupMembershipRepository groupMembershipRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.groupRepository = groupRepository;
        this.groupMembershipRepository = groupMembershipRepository;
    }

    @Override
    public ChatMessageResponse sendMessage(UUID groupId, String content, User sender) {
        Group group = getGroupOrThrow(groupId);
        validateMembership(sender, group);

        ChatMessage message = new ChatMessage(group, sender, content);
        ChatMessage saved = chatMessageRepository.save(message);

        return toResponse(saved);
    }

    @Override
    public List<ChatMessageResponse> getMessages(UUID groupId, User user) {
        Group group = getGroupOrThrow(groupId);
        validateMembership(user, group);

        return chatMessageRepository.findByGroupOrderBySentAtDesc(group).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public Page<ChatMessageResponse> getMessages(UUID groupId, User user, int page, int size) {
        Group group = getGroupOrThrow(groupId);
        validateMembership(user, group);

        return chatMessageRepository.findByGroupOrderBySentAtDesc(group, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    @Override
    public List<ChatMessageResponse> getMessagesSince(UUID groupId, Instant since, User user) {
        Group group = getGroupOrThrow(groupId);
        validateMembership(user, group);

        return chatMessageRepository.findByGroupAndSentAtAfterOrderBySentAtAsc(group, since).stream()
                .map(this::toResponse)
                .toList();
    }

    private Group getGroupOrThrow(UUID groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Groep niet gevonden"));
    }

    private void validateMembership(User user, Group group) {
        groupMembershipRepository.findByUserAndGroup(user, group)
                .orElseThrow(() -> new IllegalArgumentException("Je bent geen lid van deze groep"));
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getGroup().getId(),
                message.getSender().getId(),
                message.getSender().getUsername(),
                message.getContent(),
                message.getSentAt()
        );
    }
}

