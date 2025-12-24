package id.harissabil.locapan_backend.controller;

import id.harissabil.locapan_backend.dto.response.ApiResponse;
import id.harissabil.locapan_backend.dto.response.ListingCardResponse;
import id.harissabil.locapan_backend.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Favorites", description = "Favorites management endpoints")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{listingId}")
    @Operation(summary = "Add to favorites", description = "Add a listing to favorites")
    public ResponseEntity<ApiResponse<Void>> addToFavorites(@PathVariable String listingId) {
        favoriteService.addToFavorites(listingId);
        return ResponseEntity.ok(ApiResponse.success("Listing added to favorites", null));
    }

    @DeleteMapping("/{listingId}")
    @Operation(summary = "Remove from favorites", description = "Remove a listing from favorites")
    public ResponseEntity<ApiResponse<Void>> removeFromFavorites(@PathVariable String listingId) {
        favoriteService.removeFromFavorites(listingId);
        return ResponseEntity.ok(ApiResponse.success("Listing removed from favorites", null));
    }

    @GetMapping
    @Operation(summary = "Get favorites", description = "Get all favorite listings")
    public ResponseEntity<ApiResponse<List<ListingCardResponse>>> getFavorites() {
        List<ListingCardResponse> response = favoriteService.getFavorites();
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}

