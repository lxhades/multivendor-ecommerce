package com.chatservice.controller;

import com.chatservice.dto.ConversationView;
import com.chatservice.dto.MessageView;
import com.chatservice.service.MessagingService;
import com.common.dto.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
public class MessagingController {
    private final MessagingService service;

    public MessagingController(MessagingService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<ConversationView> open(Authentication actor, @Valid @RequestBody OpenRequest request) {
        return ApiResponse.success(service.open(userId(actor), request.shopId()));
    }

    @GetMapping
    public ApiResponse<List<ConversationView>> list(Authentication actor,
                                                    @RequestParam(defaultValue = "BUYER") Side side) {
        return ApiResponse.success(service.list(userId(actor), side == Side.SELLER));
    }

    @GetMapping("/unread")
    public ApiResponse<MessagingService.Unread> unread(Authentication actor) {
        return ApiResponse.success(service.unread(userId(actor)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ConversationView> get(Authentication actor, @PathVariable UUID id) {
        return ApiResponse.success(service.get(userId(actor), id));
    }

    @GetMapping("/{id}/messages")
    public ApiResponse<List<MessageView>> messages(Authentication actor, @PathVariable UUID id,
                                                   @RequestParam(required = false) Long after,
                                                   @RequestParam(required = false) Long before) {
        return ApiResponse.success(service.messages(userId(actor), id, after, before));
    }

    @PostMapping("/{id}/messages")
    public ApiResponse<MessageView> send(Authentication actor, @PathVariable UUID id,
                                         @Valid @RequestBody SendRequest request) {
        return ApiResponse.success(service.send(userId(actor), id, request.clientId(), request.content()));
    }

    @PostMapping("/{id}/read")
    public ApiResponse<Void> read(Authentication actor, @PathVariable UUID id) {
        service.markRead(userId(actor), id);
        return ApiResponse.success(null);
    }

    private static UUID userId(Authentication actor) {
        return UUID.fromString(actor.getName());
    }

    public enum Side { BUYER, SELLER }

    public record OpenRequest(@NotNull UUID shopId) {
    }

    public record SendRequest(
            @NotNull UUID clientId,
            @NotBlank(message = "Tin nhắn không được để trống")
            @Size(max = 1000, message = "Tin nhắn tối đa 1000 ký tự")
            String content) {
    }
}
