package nl.jensvanrozendaal.sharedlistsapimvp.service;

import nl.jensvanrozendaal.sharedlistsapimvp.domain.ChatMessage;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.Group;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.GroupMembership;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.ChatMessageResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.ChatMessageRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupMembershipRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChatServiceImplTest {

    private ChatMessageRepository chatMessageRepository;
    private GroupRepository groupRepository;
    private GroupMembershipRepository groupMembershipRepository;
    private ChatServiceImpl chatService;

    @BeforeEach
    void setUp() {
        chatMessageRepository = Mockito.mock(ChatMessageRepository.class);
        groupRepository = Mockito.mock(GroupRepository.class);
        groupMembershipRepository = Mockito.mock(GroupMembershipRepository.class);
        chatService = new ChatServiceImpl(chatMessageRepository, groupRepository, groupMembershipRepository);
    }

    @Test
    void sendMessage_savesAndReturnsMessage() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);
        group.setName("Test Group");

        User sender = new User();
        sender.setId(UUID.randomUUID());
        sender.setUsername("testuser");

        GroupMembership membership = new GroupMembership();
        membership.setUser(sender);
        membership.setGroup(group);

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(sender, group)).thenReturn(Optional.of(membership));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(inv -> {
            ChatMessage msg = inv.getArgument(0);
            msg.setId(UUID.randomUUID());
            return msg;
        });

        ChatMessageResponse response = chatService.sendMessage(groupId, "Hello!", sender);

        assertThat(response.content()).isEqualTo("Hello!");
        assertThat(response.senderUsername()).isEqualTo("testuser");
        assertThat(response.groupId()).isEqualTo(groupId);
        verify(chatMessageRepository).save(any(ChatMessage.class));
    }
    
    @Test
    void sendMessage_throwsWhenNotMember() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User nonMember = new User();
        nonMember.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(nonMember, group)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage(groupId, "Hello!", nonMember));
    }

    @Test
    void sendMessage_throwsWhenGroupNotFound() {
        UUID groupId = UUID.randomUUID();
        User sender = new User();
        sender.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> chatService.sendMessage(groupId, "Hello!", sender));
    }

    @Test
    void getMessages_returnsAllMessagesForMember() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User member = new User();
        member.setId(UUID.randomUUID());
        member.setUsername("member");

        User otherUser = new User();
        otherUser.setId(UUID.randomUUID());
        otherUser.setUsername("other");

        GroupMembership membership = new GroupMembership();
        membership.setUser(member);
        membership.setGroup(group);

        ChatMessage msg1 = new ChatMessage(group, member, "Message 1");
        msg1.setId(UUID.randomUUID());

        ChatMessage msg2 = new ChatMessage(group, otherUser, "Message 2");
        msg2.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(member, group)).thenReturn(Optional.of(membership));
        when(chatMessageRepository.findByGroupOrderBySentAtDesc(group)).thenReturn(List.of(msg2, msg1));

        List<ChatMessageResponse> messages = chatService.getMessages(groupId, member);

        assertThat(messages).hasSize(2);
        assertThat(messages.get(0).content()).isEqualTo("Message 2");
        assertThat(messages.get(1).content()).isEqualTo("Message 1");
    }

    @Test
    void getMessages_throwsWhenNotMember() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User nonMember = new User();
        nonMember.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(nonMember, group)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> chatService.getMessages(groupId, nonMember));
    }

    @Test
    void getMessagesSince_returnsNewMessages() {
        UUID groupId = UUID.randomUUID();
        Group group = new Group();
        group.setId(groupId);

        User member = new User();
        member.setId(UUID.randomUUID());
        member.setUsername("member");

        GroupMembership membership = new GroupMembership();
        membership.setUser(member);
        membership.setGroup(group);

        Instant since = Instant.now().minusSeconds(60);

        ChatMessage newMsg = new ChatMessage(group, member, "New message");
        newMsg.setId(UUID.randomUUID());

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(group));
        when(groupMembershipRepository.findByUserAndGroup(member, group)).thenReturn(Optional.of(membership));
        when(chatMessageRepository.findByGroupAndSentAtAfterOrderBySentAtAsc(group, since))
                .thenReturn(List.of(newMsg));

        List<ChatMessageResponse> messages = chatService.getMessagesSince(groupId, since, member);

        assertThat(messages).hasSize(1);
        assertThat(messages.get(0).content()).isEqualTo("New message");
    }
}

