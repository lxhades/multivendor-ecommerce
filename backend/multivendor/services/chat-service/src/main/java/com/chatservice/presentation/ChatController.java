package com.chatservice.presentation;

import com.chatservice.application.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication,
            @RequestHeader(value = "X-Guest-Id", required = false) String guestId
    ) {
        String ownerKey = resolveOwnerKey(authentication, guestId);
        ChatService.ChatTurnResult result = chatService.chat(
                request.message(),
                request.conversationId(),
                ownerKey
        );

        return ResponseEntity.ok(
                new ChatResponse(result.conversationId(), result.answer())
        );
    }

    @DeleteMapping("/chat/{conversationId}")
    public ResponseEntity<Void> clearHistory(
            @PathVariable String conversationId,
            Authentication authentication,
            @RequestHeader(value = "X-Guest-Id", required = false) String guestId
    ) {
        String ownerKey = resolveOwnerKey(authentication, guestId);
        chatService.clearConversation(conversationId, ownerKey);
        return ResponseEntity.noContent().build();
    }

    private String resolveOwnerKey(Authentication authentication, String guestId) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getName() != null
                && !authentication.getName().isBlank()) {
            return "user:" + authentication.getName();
        }
        if (guestId != null && !guestId.isBlank()) {
            return "guest:" + guestId.strip();
        }
        return "guest:anonymous";
    }

    public record ChatRequest(
            @NotBlank(message = "Message không được để trống")
            String message,
            String conversationId
    ) {}

    public record ChatResponse(
            String conversationId,
            String answer
    ) {}
}
