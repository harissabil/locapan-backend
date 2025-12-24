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
@Container(containerName = "favorites", autoCreateContainer = true)
public class Favorite {

    @Id
    private String id;

    @PartitionKey
    private String userId;

    private String listingId;

    private LocalDateTime createdAt;
}

