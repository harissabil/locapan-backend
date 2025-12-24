package id.harissabil.locapan_backend.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

import id.harissabil.locapan_backend.dto.request.SendMessageRequest;
import id.harissabil.locapan_backend.dto.response.ConversationResponse;
import id.harissabil.locapan_backend.dto.response.MessageResponse;
import id.harissabil.locapan_backend.exception.BadRequestException;
import id.harissabil.locapan_backend.exception.ForbiddenException;
import id.harissabil.locapan_backend.exception.ResourceNotFoundException;
import id.harissabil.locapan_backend.model.Listing;
import id.harissabil.locapan_backend.model.Message;
import id.harissabil.locapan_backend.model.User;
import id.harissabil.locapan_backend.repository.ListingRepository;
import id.harissabil.locapan_backend.repository.MessageRepository;
import id.harissabil.locapan_backend.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    public MessageResponse sendMessage(SendMessageRequest request) {
        User currentUser = authService.getCurrentUserEntity();

        Listing listing = listingRepository
                .findByIdAndIsDeletedFalse(request.getListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        boolean isOwner = listing.getUserId().equals(currentUser.getId());
        boolean isClaimer = currentUser.getId().equals(listing.getClaimedBy());

        if (!isOwner && !isClaimer) {
            throw new ForbiddenException("You can only message about listings you're involved with");
        }

        if (!request.getReceiverId().equals(listing.getUserId())
                && !request.getReceiverId().equals(listing.getClaimedBy())) {
            throw new BadRequestException("Invalid receiver for this listing");
        }

        if (request.getReceiverId().equals(currentUser.getId())) {
            throw new BadRequestException("You cannot send a message to yourself");
        }

        Message message = Message.builder()
                .id(UUID.randomUUID().toString())
                .listingId(request.getListingId())
                .senderId(currentUser.getId())
                .receiverId(request.getReceiverId())
                .content(request.getContent())
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        message = messageRepository.save(message);

        log.info(
                "Message sent from {} to {} for listing {}",
                currentUser.getId(),
                request.getReceiverId(),
                request.getListingId()
        );

        return mapToMessageResponse(message);
    }

    public List<ConversationResponse> getConversations() {
        User currentUser = authService.getCurrentUserEntity();

        List<Message> userMessages =
                messageRepository.findBySenderIdOrReceiverIdAndIsDeletedFalseOrderByCreatedAtDesc(
                        currentUser.getId(),
                        currentUser.getId()
                );

        Map<String, List<Message>> messagesByListing =
                userMessages.stream()
                        .collect(Collectors.groupingBy(Message::getListingId));

        List<ConversationResponse> conversations = new ArrayList<>();

        for (Map.Entry<String, List<Message>> entry : messagesByListing.entrySet()) {
            String listingId = entry.getKey();
            List<Message> messages = entry.getValue();

            Listing listing = listingRepository
                    .findByIdAndIsDeletedFalse(listingId)
                    .orElse(null);
            if (listing == null) continue;

            String otherUserId =
                    messages.get(0).getSenderId().equals(currentUser.getId())
                            ? messages.get(0).getReceiverId()
                            : messages.get(0).getSenderId();

            User otherUser = userRepository.findById(otherUserId).orElse(null);
            if (otherUser == null) continue;

            Message lastMessage =
                    messages.stream()
                            .max(Comparator.comparing(Message::getCreatedAt))
                            .orElse(messages.get(0));

            long unreadCount =
                    messages.stream()
                            .filter(m ->
                                    m.getReceiverId().equals(currentUser.getId())
                                            && !m.getIsRead()
                            )
                            .count();

            ConversationResponse conversation =
                    ConversationResponse.builder()
                            .listingId(listingId)
                            .listingTitle(listing.getTitle())
                            .listingThumbnail(
                                    listing.getImageUrls() != null
                                            && !listing.getImageUrls().isEmpty()
                                            ? listing.getImageUrls().get(0)
                                            : null
                            )
                            .otherUserId(otherUserId)
                            .otherUserName(otherUser.getFullName())
                            .otherUserProfilePicture(otherUser.getProfilePictureUrl())
                            .lastMessage(lastMessage.getContent())
                            .lastMessageTime(lastMessage.getCreatedAt())
                            .unreadCount((int) unreadCount)
                            .build();

            conversations.add(conversation);
        }

        conversations.sort(
                Comparator.comparing(ConversationResponse::getLastMessageTime).reversed()
        );

        return conversations;
    }

    public List<MessageResponse> getMessagesByListing(String listingId) {
        User currentUser = authService.getCurrentUserEntity();

        Listing listing = listingRepository
                .findByIdAndIsDeletedFalse(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        boolean isOwner = listing.getUserId().equals(currentUser.getId());
        boolean isClaimer = currentUser.getId().equals(listing.getClaimedBy());

        if (!isOwner && !isClaimer) {
            throw new ForbiddenException(
                    "You can only view messages for listings you're involved with"
            );
        }

        List<Message> messages =
                messageRepository.findByListingIdAndIsDeletedFalseOrderByCreatedAtAsc(listingId);

        return messages.stream()
                .map(this::mapToMessageResponse)
                .collect(Collectors.toList());
    }

    public MessageResponse markMessageAsRead(String messageId) {
        User currentUser = authService.getCurrentUserEntity();

        Message message =
                messageRepository
                        .findById(messageId)
                        .orElseThrow(() -> new ResourceNotFoundException("Message not found"));

        if (!message.getReceiverId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only mark your own messages as read");
        }

        message.setIsRead(true);
        message = messageRepository.save(message);

        log.info("Message marked as read: {}", messageId);

        return mapToMessageResponse(message);
    }

    private MessageResponse mapToMessageResponse(Message message) {
        User sender =
                userRepository.findById(message.getSenderId()).orElse(null);

        return MessageResponse.builder()
                .id(message.getId())
                .listingId(message.getListingId())
                .senderId(message.getSenderId())
                .receiverId(message.getReceiverId())
                .content(message.getContent())
                .isRead(message.getIsRead())
                .createdAt(message.getCreatedAt())
                .sender(
                        sender != null
                                ? MessageResponse.UserBasicInfo.builder()
                                .id(sender.getId())
                                .fullName(sender.getFullName())
                                .profilePictureUrl(sender.getProfilePictureUrl())
                                .build()
                                : null
                )
                .build();
    }
}