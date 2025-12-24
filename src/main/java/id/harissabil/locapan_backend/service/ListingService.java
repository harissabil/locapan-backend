package id.harissabil.locapan_backend.service;

import id.harissabil.locapan_backend.dto.request.CreateListingRequest;
import id.harissabil.locapan_backend.dto.request.UpdateListingRequest;
import id.harissabil.locapan_backend.dto.response.ListingCardResponse;
import id.harissabil.locapan_backend.dto.response.ListingResponse;
import id.harissabil.locapan_backend.dto.response.PageResponse;
import id.harissabil.locapan_backend.exception.BadRequestException;
import id.harissabil.locapan_backend.exception.ForbiddenException;
import id.harissabil.locapan_backend.exception.ResourceNotFoundException;
import id.harissabil.locapan_backend.model.Listing;
import id.harissabil.locapan_backend.model.User;
import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import id.harissabil.locapan_backend.repository.ListingRepository;
import id.harissabil.locapan_backend.repository.UserRepository;
import id.harissabil.locapan_backend.util.DistanceCalculator;
import id.harissabil.locapan_backend.util.TimeAgoFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final BlobStorageService blobStorageService;
    private final DistanceCalculator distanceCalculator;
    private final TimeAgoFormatter timeAgoFormatter;

    public ListingResponse createListing(CreateListingRequest request, MultipartFile image) {
        User currentUser = authService.getCurrentUserEntity();

        // Generate listing ID first
        String listingId = UUID.randomUUID().toString();

        // Handle image upload
        List<String> imageUrls = new ArrayList<>();
        if (image != null && !image.isEmpty()) {
            String imageUrl = blobStorageService.uploadImage(image, currentUser.getId(), listingId);
            imageUrls.add(imageUrl);
        }

        Listing listing = Listing.builder()
                .id(listingId)
                .userId(currentUser.getId())
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .quantity(request.getQuantity())
                .expiryDate(request.getExpiryDate())
                .imageUrls(imageUrls)
                .location(Listing.Location.builder()
                        .latitude(request.getLocation().getLatitude())
                        .longitude(request.getLocation().getLongitude())
                        .address(request.getLocation().getAddress())
                        .build())
                .status(ListingStatus.AVAILABLE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        listing = listingRepository.save(listing);

        log.info("Listing created: {} by user: {}", listing.getId(), currentUser.getId());

        return mapToListingResponse(listing);
    }

    public ListingResponse getListingById(String id) {
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        return mapToListingResponse(listing);
    }

    public ListingResponse updateListing(String id, UpdateListingRequest request, MultipartFile image) {
        User currentUser = authService.getCurrentUserEntity();
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!listing.getUserId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only update your own listings");
        }

        if (request.getTitle() != null) {
            listing.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            listing.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            listing.setCategory(request.getCategory());
        }
        if (request.getQuantity() != null) {
            listing.setQuantity(request.getQuantity());
        }
        if (request.getExpiryDate() != null) {
            listing.setExpiryDate(request.getExpiryDate());
        }

        // Handle image upload
        if (image != null && !image.isEmpty()) {
            // Delete old images if they exist
            if (listing.getImageUrls() != null && !listing.getImageUrls().isEmpty()) {
                blobStorageService.deleteImages(listing.getImageUrls());
            }

            // Upload new image
            String imageUrl = blobStorageService.uploadImage(image, currentUser.getId(), listing.getId());
            listing.setImageUrls(List.of(imageUrl));
        }

        if (request.getLocation() != null) {
            Listing.Location location = listing.getLocation();
            if (request.getLocation().getLatitude() != null) {
                location.setLatitude(request.getLocation().getLatitude());
            }
            if (request.getLocation().getLongitude() != null) {
                location.setLongitude(request.getLocation().getLongitude());
            }
            if (request.getLocation().getAddress() != null) {
                location.setAddress(request.getLocation().getAddress());
            }
        }

        listing.setUpdatedAt(LocalDateTime.now());
        listing = listingRepository.save(listing);

        log.info("Listing updated: {}", listing.getId());

        return mapToListingResponse(listing);
    }

    public void deleteListing(String id) {
        User currentUser = authService.getCurrentUserEntity();
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!listing.getUserId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only delete your own listings");
        }

        // Delete associated images from blob storage
        if (listing.getImageUrls() != null && !listing.getImageUrls().isEmpty()) {
            blobStorageService.deleteImages(listing.getImageUrls());
        }

        listing.setIsDeleted(true);
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);

        log.info("Listing deleted: {}", listing.getId());
    }

    public ListingResponse toggleListingStatus(String id) {
        User currentUser = authService.getCurrentUserEntity();
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!listing.getUserId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only update your own listings");
        }

        if (listing.getStatus() == ListingStatus.AVAILABLE) {
            listing.setStatus(ListingStatus.CLAIMED);
        } else if (listing.getStatus() == ListingStatus.CLAIMED) {
            listing.setStatus(ListingStatus.AVAILABLE);
            listing.setClaimedBy(null);
            listing.setClaimedAt(null);
        }

        listing.setUpdatedAt(LocalDateTime.now());
        listing = listingRepository.save(listing);

        log.info("Listing status toggled: {} to {}", listing.getId(), listing.getStatus());

        return mapToListingResponse(listing);
    }

    public List<ListingResponse> getMyListings() {
        User currentUser = authService.getCurrentUserEntity();
        List<Listing> listings = listingRepository.findByUserIdAndIsDeletedFalse(currentUser.getId());

        return listings.stream()
                .map(this::mapToListingResponse)
                .collect(Collectors.toList());
    }

    public ListingResponse claimListing(String id) {
        User currentUser = authService.getCurrentUserEntity();
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (listing.getUserId().equals(currentUser.getId())) {
            throw new BadRequestException("You cannot claim your own listing");
        }

        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new BadRequestException("Listing is not available for claiming");
        }

        // Check if user has any active claims
        List<Listing> userClaims = listingRepository.findByClaimedByAndIsDeletedFalse(currentUser.getId());
        if (!userClaims.isEmpty()) {
            throw new BadRequestException("You can only have one active claim at a time");
        }

        listing.setStatus(ListingStatus.CLAIMED);
        listing.setClaimedBy(currentUser.getId());
        listing.setClaimedAt(LocalDateTime.now());
        listing.setUpdatedAt(LocalDateTime.now());
        listing = listingRepository.save(listing);

        log.info("Listing claimed: {} by user: {}", listing.getId(), currentUser.getId());

        return mapToListingResponse(listing);
    }

    public ListingResponse unclaimListing(String id) {
        User currentUser = authService.getCurrentUserEntity();
        Listing listing = listingRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!currentUser.getId().equals(listing.getClaimedBy())) {
            throw new ForbiddenException("You can only unclaim listings you have claimed");
        }

        listing.setStatus(ListingStatus.AVAILABLE);
        listing.setClaimedBy(null);
        listing.setClaimedAt(null);
        listing.setUpdatedAt(LocalDateTime.now());
        listing = listingRepository.save(listing);

        log.info("Listing unclaimed: {}", listing.getId());

        return mapToListingResponse(listing);
    }

    public PageResponse<ListingCardResponse> getNearbyListings(
            Double lat, Double lng, Double radius, int page, int size) {

        List<Listing> allListings = listingRepository.findByStatusAndIsDeletedFalse(ListingStatus.AVAILABLE);

        List<ListingCardResponse> nearbyListings = allListings.stream()
                .map(listing -> {
                    double distance = distanceCalculator.calculateDistance(
                            lat, lng,
                            listing.getLocation().getLatitude(),
                            listing.getLocation().getLongitude()
                    );
                    if (distance <= radius) {
                        return mapToListingCardResponse(listing, distance, false);
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(ListingCardResponse::getDistance))
                .collect(Collectors.toList());

        return paginateResults(nearbyListings, page, size);
    }

    public PageResponse<ListingCardResponse> searchListings(
            Double lat, Double lng, Double radius, Category category,
            Boolean isUrgent, String sortBy, int page, int size) {

        List<Listing> allListings = listingRepository.findByStatusAndIsDeletedFalse(ListingStatus.AVAILABLE);

        List<ListingCardResponse> results = allListings.stream()
                .filter(listing -> {
                    double distance = distanceCalculator.calculateDistance(
                            lat, lng,
                            listing.getLocation().getLatitude(),
                            listing.getLocation().getLongitude()
                    );
                    if (distance > radius) return false;
                    if (category != null && listing.getCategory() != category) return false;
                    if (isUrgent != null && isUrgent && !isListingUrgent(listing)) return false;
                    return true;
                })
                .map(listing -> {
                    double distance = distanceCalculator.calculateDistance(
                            lat, lng,
                            listing.getLocation().getLatitude(),
                            listing.getLocation().getLongitude()
                    );
                    return mapToListingCardResponse(listing, distance, false);
                })
                .collect(Collectors.toList());

        // Apply sorting
        if ("createdAt".equals(sortBy)) {
            results.sort(Comparator.comparing(ListingCardResponse::getCreatedAt).reversed());
        } else if ("expiryDate".equals(sortBy)) {
            results.sort(Comparator.comparing(ListingCardResponse::getExpiryDate));
        } else {
            results.sort(Comparator.comparingDouble(ListingCardResponse::getDistance));
        }

        return paginateResults(results, page, size);
    }

    public PageResponse<ListingCardResponse> getUrgentListings(
            Double lat, Double lng, Double radius, int page, int size) {

        List<Listing> allListings = listingRepository.findByStatusAndIsDeletedFalse(ListingStatus.AVAILABLE);

        List<ListingCardResponse> urgentListings = allListings.stream()
                .filter(this::isListingUrgent)
                .map(listing -> {
                    double distance = lat != null && lng != null ?
                            distanceCalculator.calculateDistance(
                                    lat, lng,
                                    listing.getLocation().getLatitude(),
                                    listing.getLocation().getLongitude()
                            ) : 0.0;

                    if (lat != null && lng != null && distance > radius) {
                        return null;
                    }

                    return mapToListingCardResponse(listing, distance, true);
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ListingCardResponse::getExpiryDate))
                .collect(Collectors.toList());

        return paginateResults(urgentListings, page, size);
    }

    private boolean isListingUrgent(Listing listing) {
        Duration duration = Duration.between(LocalDateTime.now(), listing.getExpiryDate());
        return duration.toHours() <= 24 && duration.toHours() >= 0;
    }

    private ListingCardResponse mapToListingCardResponse(Listing listing, double distance, boolean includePhone) {
        User owner = userRepository.findById(listing.getUserId()).orElse(null);

        User currentUser = null;
        try {
            currentUser = authService.getCurrentUserEntity();
        } catch (Exception e) {
            // User not authenticated
        }

        boolean showPhone = includePhone ||
                (currentUser != null && listing.getClaimedBy() != null &&
                 listing.getClaimedBy().equals(currentUser.getId()));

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
                .distance(distance)
                .isUrgent(isListingUrgent(listing))
                .status(listing.getStatus())
                .owner(owner != null ? ListingCardResponse.OwnerResponse.builder()
                        .id(owner.getId())
                        .fullName(owner.getFullName())
                        .profilePictureUrl(owner.getProfilePictureUrl())
                        .phoneNumber(showPhone ? owner.getPhoneNumber() : null)
                        .build() : null)
                .createdAt(listing.getCreatedAt())
                .timeAgo(timeAgoFormatter.format(listing.getCreatedAt()))
                .build();
    }

    private ListingResponse mapToListingResponse(Listing listing) {
        return ListingResponse.builder()
                .id(listing.getId())
                .userId(listing.getUserId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .category(listing.getCategory())
                .quantity(listing.getQuantity())
                .expiryDate(listing.getExpiryDate())
                .imageUrls(listing.getImageUrls())
                .location(ListingResponse.LocationResponse.builder()
                        .latitude(listing.getLocation().getLatitude())
                        .longitude(listing.getLocation().getLongitude())
                        .address(listing.getLocation().getAddress())
                        .build())
                .status(listing.getStatus())
                .claimedBy(listing.getClaimedBy())
                .claimedAt(listing.getClaimedAt())
                .createdAt(listing.getCreatedAt())
                .updatedAt(listing.getUpdatedAt())
                .isUrgent(isListingUrgent(listing))
                .build();
    }

    private <T> PageResponse<T> paginateResults(List<T> results, int page, int size) {
        int totalElements = results.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<T> pageData = fromIndex < totalElements ?
                results.subList(fromIndex, toIndex) : new ArrayList<>();

        return PageResponse.<T>builder()
                .data(pageData)
                .pagination(PageResponse.PaginationInfo.builder()
                        .page(page)
                        .size(size)
                        .totalElements((long) totalElements)
                        .totalPages(totalPages)
                        .build())
                .build();
    }
}

