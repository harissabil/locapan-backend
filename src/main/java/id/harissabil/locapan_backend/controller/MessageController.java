package id.harissabil.locapan_backend.controller;

import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import id.harissabil.locapan_backend.service.MessageService;
import id.harissabil.locapan_backend.dto.request.SendMessageRequest;
import id.harissabil.locapan_backend.dto.response.ApiResponse;
import id.harissabil.locapan_backend.dto.response.ConversationResponse;
import id.harissabil.locapan_backend.dto.response.MessageResponse;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Messages", description = "Messaging system endpoints")
public class MessageController {

    private final MessageService messageService;

    @Operation(
            summary = "Send a message",
            description = "Send a message about a listing"
    )
    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            @Valid @RequestBody SendMessageRequest request
    ) {
        MessageResponse response = messageService.sendMessage(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message sent successfully", response));
    }

    @Operation(
            summary = "Get all conversations",
            description = "Get all conversations for the current user"
    )
    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getConversations() {
        List<ConversationResponse> response = messageService.getConversations();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Get messages for a listing",
            description = "Get all messages for a specific listing"
    )
    @GetMapping("/conversations/{listingId}")
    public ResponseEntity<ApiResponse<List<MessageResponse>>> getMessagesByListing(
            @PathVariable String listingId
    ) {
        List<MessageResponse> response =
                messageService.getMessagesByListing(listingId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Mark message as read",
            description = "Mark a message as read"
    )
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<MessageResponse>> markMessageAsRead(
            @PathVariable String id
    ) {
        MessageResponse response = messageService.markMessageAsRead(id);
        return ResponseEntity.ok(
                ApiResponse.success("Message marked as read", response)
        );
    }
}
