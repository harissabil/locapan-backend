package id.harissabil.locapan_backend.dto.response;

import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import id.harissabil.locapan_backend.model.enums.Quantity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingResponse {
    private String id;
    private String userId;
    private String title;
    private String description;
    private Category category;
    private Quantity quantity;
    private LocalDateTime expiryDate;
    private List<String> imageUrls;
    private LocationResponse location;
    private ListingStatus status;
    private String claimedBy;
    private LocalDateTime claimedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isUrgent;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationResponse {
        private Double latitude;
        private Double longitude;
        private String address;
    }
}

