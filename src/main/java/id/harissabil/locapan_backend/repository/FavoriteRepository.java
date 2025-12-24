package id.harissabil.locapan_backend.repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;
import id.harissabil.locapan_backend.model.Favorite;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends CosmosRepository<Favorite, String> {

    List<Favorite> findByUserId(String userId);

    Optional<Favorite> findByUserIdAndListingId(String userId, String listingId);

    boolean existsByUserIdAndListingId(String userId, String listingId);

    void deleteByUserIdAndListingId(String userId, String listingId);
}

