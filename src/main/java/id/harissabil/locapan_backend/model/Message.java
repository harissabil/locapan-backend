package id.harissabil.locapan_backend.model;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Container(containerName = "messages", autoCreateContainer = true)
public class Message {

    @Id
    private String id;

    @PartitionKey
    private String listingId;

    private String senderId;

    private String receiverId;

    private String content;

    private Boolean isRead;

    private LocalDateTime createdAt;

    private Boolean isDeleted;
}

