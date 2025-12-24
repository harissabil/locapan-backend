package id.harissabil.locapan_backend.controller;

import id.harissabil.locapan_backend.dto.request.CreateListingRequest;
import id.harissabil.locapan_backend.dto.request.UpdateListingRequest;
import id.harissabil.locapan_backend.dto.response.ApiResponse;
import id.harissabil.locapan_backend.dto.response.ListingCardResponse;
import id.harissabil.locapan_backend.dto.response.ListingResponse;
import id.harissabil.locapan_backend.dto.response.PageResponse;
import id.harissabil.locapan_backend.model.enums.Category;
import id.harissabil.locapan_backend.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Listings", description = "Food listing management endpoints")
public class ListingController {

    private final ListingService listingService;

    @PostMapping
    @Operation(summary = "Create a new listing", description = "Create a new food listing")
    public ResponseEntity<ApiResponse<ListingResponse>> createListing(@Valid @RequestBody CreateListingRequest request) {
        ListingResponse response = listingService.createListing(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Listing created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get listing by ID", description = "Get detailed information about a specific listing")
    public ResponseEntity<ApiResponse<ListingResponse>> getListingById(@PathVariable String id) {
        ListingResponse response = listingService.getListingById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update listing", description = "Update a listing (owner only)")
    public ResponseEntity<ApiResponse<ListingResponse>> updateListing(
            @PathVariable String id,
            @Valid @RequestBody UpdateListingRequest request) {
        ListingResponse response = listingService.updateListing(id, request);
        return ResponseEntity.ok(ApiResponse.success("Listing updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete listing", description = "Soft delete a listing (owner only)")
    public ResponseEntity<ApiResponse<Void>> deleteListing(@PathVariable String id) {
        listingService.deleteListing(id);
        return ResponseEntity.ok(ApiResponse.success("Listing deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Toggle listing status", description = "Toggle between AVAILABLE and CLAIMED status")
    public ResponseEntity<ApiResponse<ListingResponse>> toggleListingStatus(@PathVariable String id) {
        ListingResponse response = listingService.toggleListingStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Listing status updated", response));
    }

    @GetMapping("/my-listings")
    @Operation(summary = "Get user's listings", description = "Get all listings created by the current user")
    public ResponseEntity<ApiResponse<List<ListingResponse>>> getMyListings() {
        List<ListingResponse> response = listingService.getMyListings();
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{id}/claim")
    @Operation(summary = "Claim a listing", description = "Claim an available listing")
    public ResponseEntity<ApiResponse<ListingResponse>> claimListing(@PathVariable String id) {
        ListingResponse response = listingService.claimListing(id);
        return ResponseEntity.ok(ApiResponse.success("Listing claimed successfully", response));
    }

    @PostMapping("/{id}/unclaim")
    @Operation(summary = "Unclaim a listing", description = "Unclaim a previously claimed listing")
    public ResponseEntity<ApiResponse<ListingResponse>> unclaimListing(@PathVariable String id) {
        ListingResponse response = listingService.unclaimListing(id);
        return ResponseEntity.ok(ApiResponse.success("Listing unclaimed successfully", response));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Get nearby listings", description = "Get listings within a specified radius")
    public ResponseEntity<ApiResponse<PageResponse<ListingCardResponse>>> getNearbyListings(
            @Parameter(description = "Latitude") @RequestParam Double lat,
            @Parameter(description = "Longitude") @RequestParam Double lng,
            @Parameter(description = "Radius in kilometers (default: 5, max: 50)")
            @RequestParam(defaultValue = "5") Double radius,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        if (radius > 50) {
            radius = 50.0;
        }

        PageResponse<ListingCardResponse> response = listingService.getNearbyListings(lat, lng, radius, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search listings", description = "Search listings with filters")
    public ResponseEntity<ApiResponse<PageResponse<ListingCardResponse>>> searchListings(
            @Parameter(description = "Latitude") @RequestParam Double lat,
            @Parameter(description = "Longitude") @RequestParam Double lng,
            @Parameter(description = "Radius in kilometers (default: 5, max: 50)")
            @RequestParam(defaultValue = "5") Double radius,
            @Parameter(description = "Category filter") @RequestParam(required = false) Category category,
            @Parameter(description = "Show only urgent listings") @RequestParam(required = false) Boolean isUrgent,
            @Parameter(description = "Sort by: distance, createdAt, expiryDate")
            @RequestParam(defaultValue = "distance") String sortBy,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        if (radius > 50) {
            radius = 50.0;
        }

        PageResponse<ListingCardResponse> response = listingService.searchListings(
                lat, lng, radius, category, isUrgent, sortBy, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/urgent")
    @Operation(summary = "Get urgent listings", description = "Get listings expiring within 24 hours")
    public ResponseEntity<ApiResponse<PageResponse<ListingCardResponse>>> getUrgentListings(
            @Parameter(description = "Latitude (optional)") @RequestParam(required = false) Double lat,
            @Parameter(description = "Longitude (optional)") @RequestParam(required = false) Double lng,
            @Parameter(description = "Radius in kilometers (default: 50)")
            @RequestParam(defaultValue = "50") Double radius,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") int size) {

        PageResponse<ListingCardResponse> response = listingService.getUrgentListings(
                lat, lng, radius, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}

