package id.harissabil.locapan_backend.service;

import id.harissabil.locapan_backend.dto.response.ListingCardResponse;
import id.harissabil.locapan_backend.exception.BadRequestException;
import id.harissabil.locapan_backend.exception.ResourceNotFoundException;
import id.harissabil.locapan_backend.model.Favorite;
import id.harissabil.locapan_backend.model.Listing;
import id.harissabil.locapan_backend.model.User;
import id.harissabil.locapan_backend.repository.FavoriteRepository;
import id.harissabil.locapan_backend.repository.ListingRepository;
import id.harissabil.locapan_backend.repository.UserRepository;
import id.harissabil.locapan_backend.util.DistanceCalculator;
import id.harissabil.locapan_backend.util.TimeAgoFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final DistanceCalculator distanceCalculator;
    private final TimeAgoFormatter timeAgoFormatter;

    public void addToFavorites(String listingId) {
        User currentUser = authService.getCurrentUserEntity();

        Listing listing = listingRepository.findByIdAndIsDeletedFalse(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (favoriteRepository.existsByUserIdAndListingId(currentUser.getId(), listingId)) {
            throw new BadRequestException("Listing already in favorites");
        }

        Favorite favorite = Favorite.builder()
                .id(UUID.randomUUID().toString())
                .userId(currentUser.getId())
                .listingId(listingId)
                .createdAt(LocalDateTime.now())
                .build();

        favoriteRepository.save(favorite);

        log.info("Listing {} added to favorites by user {}", listingId, currentUser.getId());
    }

    public void removeFromFavorites(String listingId) {
        User currentUser = authService.getCurrentUserEntity();

        Favorite favorite = favoriteRepository.findByUserIdAndListingId(currentUser.getId(), listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite not found"));

        favoriteRepository.delete(favorite);

        log.info("Listing {} removed from favorites by user {}", listingId, currentUser.getId());
    }

    public List<ListingCardResponse> getFavorites() {
        User currentUser = authService.getCurrentUserEntity();

        List<Favorite> favorites = favoriteRepository.findByUserId(currentUser.getId());

        return favorites.stream()
                .map(favorite -> {
                    Listing listing = listingRepository.findByIdAndIsDeletedFalse(favorite.getListingId())
                            .orElse(null);
                    if (listing == null) return null;

                    return mapToListingCardResponse(listing);
                })
                .filter(response -> response != null)
                .collect(Collectors.toList());
    }

    private ListingCardResponse mapToListingCardResponse(Listing listing) {
        User owner = userRepository.findById(listing.getUserId()).orElse(null);

        return ListingCardResponse.builder()
                .id(listing.getId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .category(listing.getCategory())
                .quantity(listing.getQuantity())
                .expiryDate(listing.getExpiryDate())
                .thumbnailUrl(listing.getImageUrls() != null && !listing.getImageUrls().isEmpty()
                        ? listing.getImageUrls().get(0) : null)
                .location(ListingCardResponse.LocationResponse.builder()
                        .latitude(listing.getLocation().getLatitude())
                        .longitude(listing.getLocation().getLongitude())
                        .address(listing.getLocation().getAddress())
                        .build())
                .distance(null)
                .isUrgent(isListingUrgent(listing))
                .status(listing.getStatus())
                .owner(owner != null ? ListingCardResponse.OwnerResponse.builder()
                        .id(owner.getId())
                        .fullName(owner.getFullName())
                        .profilePictureUrl(owner.getProfilePictureUrl())
                        .phoneNumber(null)
                        .build() : null)
                .createdAt(listing.getCreatedAt())
                .timeAgo(timeAgoFormatter.format(listing.getCreatedAt()))
                .build();
    }

    private boolean isListingUrgent(Listing listing) {
        Duration duration = Duration.between(LocalDateTime.now(), listing.getExpiryDate());
        return duration.toHours() <= 24 && duration.toHours() >= 0;
    }
}

