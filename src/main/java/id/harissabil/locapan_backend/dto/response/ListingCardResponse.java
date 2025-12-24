package id.harissabil.locapan_backend.dto.response;

import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import id.harissabil.locapan_backend.model.enums.Quantity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingCardResponse {
    private String id;
    private String title;
    private String description;
    private Category category;
    private Quantity quantity;
    private LocalDateTime expiryDate;
    private String thumbnailUrl;
    private LocationResponse location;
    private Double distance;
    private Boolean isUrgent;
    private ListingStatus status;
    private OwnerResponse owner;
    private LocalDateTime createdAt;
    private String timeAgo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationResponse {
        private Double latitude;
        private Double longitude;
        private String address;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OwnerResponse {
        private String id;
        private String fullName;
        private String profilePictureUrl;
        private String phoneNumber;
    }
}

