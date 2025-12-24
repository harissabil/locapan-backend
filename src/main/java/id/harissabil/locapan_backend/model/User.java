package id.harissabil.locapan_backend.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import lombok.NoArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;
import com.azure.spring.data.cosmos.core.mapping.Container;

@Container(containerName = "users", autoCreateContainer = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class User {
    private Boolean isDeleted;

    private Boolean isActive;

    private LocalDateTime updatedAt;

    private LocalDateTime createdAt;

    private String profilePictureUrl;

    private String fullName;

    private String phoneNumber;

    private String password;

    private String email;

    @PartitionKey
    @Id
    private String id;
}







