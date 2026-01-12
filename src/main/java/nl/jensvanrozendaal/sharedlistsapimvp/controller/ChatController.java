package nl.jensvanrozendaal.sharedlistsapimvp.controller;

import jakarta.validation.Valid;
import nl.jensvanrozendaal.sharedlistsapimvp.domain.User;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.ChatMessageResponse;
import nl.jensvanrozendaal.sharedlistsapimvp.dto.SendMessageRequest;
import nl.jensvanrozendaal.sharedlistsapimvp.repository.UserRepository;
import nl.jensvanrozendaal.sharedlistsapimvp.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/groups/{groupId}/chat")
@Validated
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;
    private final UserRepository userRepository;

    public ChatController(ChatService chatService, UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    /**
     * Send a message to the group chat.
     */
    @PostMapping
    public ResponseEntity<ChatMessageResponse> sendMessage(
            @PathVariable UUID groupId,
            @Valid @RequestBody SendMessageRequest request) {
        logger.info("Received message request for group {}: {}", groupId, request.content());
        ChatMessageResponse response = chatService.sendMessage(groupId, request.content(), currentUser());
        return ResponseEntity.ok(response);
    }

    /**
     * Get all messages for a group (newest first).
     * Use pagination parameters for large chats.
     */
    @GetMapping
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable UUID groupId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        if (page != null && size != null) {
            Page<ChatMessageResponse> pagedResult = chatService.getMessages(groupId, currentUser(), page, size);
            return ResponseEntity.ok(pagedResult.getContent());
        }

        List<ChatMessageResponse> messages = chatService.getMessages(groupId, currentUser());
        return ResponseEntity.ok(messages);
    }

    /**
     * Get new messages since a timestamp (for polling).
     * Use this endpoint to fetch only new messages after a certain point in time.
     */
    @GetMapping("/since")
    public ResponseEntity<List<ChatMessageResponse>> getMessagesSince(
            @PathVariable UUID groupId,
            @RequestParam Instant since) {
        List<ChatMessageResponse> messages = chatService.getMessagesSince(groupId, since, currentUser());
        return ResponseEntity.ok(messages);
    }
}

