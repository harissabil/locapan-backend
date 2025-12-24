package id.harissabil.locapan_backend.model;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;
import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import id.harissabil.locapan_backend.model.enums.Quantity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Container(containerName = "listings", autoCreateContainer = true)
public class Listing {

    @Id
    private String id;

    @PartitionKey
    private String userId;

    private String title;

    private String description;

    private Category category;

    private Quantity quantity;

    private LocalDateTime expiryDate;

    private List<String> imageUrls;

    private Location location;

    private ListingStatus status;

    private String claimedBy;

    private LocalDateTime claimedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Boolean isDeleted;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Location {
        private Double latitude;
        private Double longitude;
        private String address;
    }
}

