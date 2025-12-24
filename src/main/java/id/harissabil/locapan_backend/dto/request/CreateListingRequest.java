package id.harissabil.locapan_backend.dto.request;

import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.model.enums.Quantity;
import id.harissabil.locapan_backend.validator.FutureDate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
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
public class CreateListingRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Quantity is required")
    private Quantity quantity;

    @NotNull(message = "Expiry date is required")
    @FutureDate(message = "Expiry date must be in the future")
    private LocalDateTime expiryDate;

    @Size(max = 5, message = "Maximum 5 images allowed")
    private List<String> imageUrls;

    @NotNull(message = "Location is required")
    @Valid
    private LocationRequest location;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationRequest {

        @NotNull(message = "Latitude is required")
        @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
        private Double latitude;

        @NotNull(message = "Longitude is required")
        @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
        private Double longitude;

        @NotBlank(message = "Address is required")
        private String address;
    }
}

