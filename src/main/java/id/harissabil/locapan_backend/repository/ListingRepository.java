package id.harissabil.locapan_backend.repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;
import com.azure.spring.data.cosmos.repository.Query;
import id.harissabil.locapan_backend.model.Listing;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ListingRepository extends CosmosRepository<Listing, String> {

    Optional<Listing> findByIdAndIsDeletedFalse(String id);

    List<Listing> findByUserIdAndIsDeletedFalse(String userId);

    List<Listing> findByStatusAndIsDeletedFalse(ListingStatus status);

    @Query("SELECT * FROM c WHERE c.status = @status AND c.isDeleted = false AND c.expiryDate < @now")
    List<Listing> findExpiredListings(@Param("status") String status, @Param("now") LocalDateTime now);

    List<Listing> findByClaimedByAndIsDeletedFalse(String userId);

    @Query("SELECT * FROM c WHERE c.isDeleted = false AND c.status = 'AVAILABLE' ORDER BY c.createdAt DESC")
    List<Listing> findAllActiveListings();
}

