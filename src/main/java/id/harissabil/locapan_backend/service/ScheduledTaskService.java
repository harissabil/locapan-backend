package id.harissabil.locapan_backend.service;

import id.harissabil.locapan_backend.model.Listing;
import id.harissabil.locapan_backend.model.enums.ListingStatus;
import id.harissabil.locapan_backend.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScheduledTaskService {

    private final ListingRepository listingRepository;

    /**
     * Update expired listings every hour
     */
    @Scheduled(cron = "0 0 * * * *")
    public void updateExpiredListings() {
        log.info("Running scheduled task to update expired listings");

        List<Listing> expiredListings = listingRepository.findExpiredListings(
                ListingStatus.AVAILABLE.name(), LocalDateTime.now());

        expiredListings.addAll(listingRepository.findExpiredListings(
                ListingStatus.CLAIMED.name(), LocalDateTime.now()));

        for (Listing listing : expiredListings) {
            listing.setStatus(ListingStatus.EXPIRED);
            listing.setUpdatedAt(LocalDateTime.now());
            listingRepository.save(listing);
            log.info("Listing {} marked as expired", listing.getId());
        }

        log.info("Completed updating {} expired listings", expiredListings.size());
    }

    /**
     * Clean up soft-deleted records older than 90 days (run daily at 2 AM)
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void cleanupOldDeletedRecords() {
        log.info("Running scheduled task to cleanup old deleted records");

        // This is a placeholder for future implementation
        // Cosmos DB will handle TTL if configured

        log.info("Completed cleanup task");
    }
}

