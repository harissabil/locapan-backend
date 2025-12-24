package id.harissabil.locapan_backend.repository;

import com.azure.spring.data.cosmos.repository.CosmosRepository;
import id.harissabil.locapan_backend.model.Message;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends CosmosRepository<Message, String> {

    List<Message> findByListingIdAndIsDeletedFalseOrderByCreatedAtAsc(String listingId);

    List<Message> findBySenderIdOrReceiverIdAndIsDeletedFalseOrderByCreatedAtDesc(String senderId, String receiverId);

    List<Message> findByReceiverIdAndIsReadFalseAndIsDeletedFalse(String receiverId);
}

