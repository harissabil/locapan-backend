package id.harissabil.locapan_backend.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import id.harissabil.locapan_backend.exception.BadRequestException;
import id.harissabil.locapan_backend.util.ImageCompressor;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.UUID;

@Service
@Slf4j
public class BlobStorageService {

    @Value("${spring.cloud.azure.storage.blob.connection-string}")
    private String connectionString;

    @Value("${spring.cloud.azure.storage.blob.container-name}")
    private String containerName;

    private final ImageCompressor imageCompressor;
    private BlobContainerClient containerClient;

    public BlobStorageService(ImageCompressor imageCompressor) {
        this.imageCompressor = imageCompressor;
    }

    @PostConstruct
    public void init() {
        try {
            BlobServiceClient blobServiceClient = new BlobServiceClientBuilder()
                    .connectionString(connectionString)
                    .buildClient();

            containerClient = blobServiceClient.getBlobContainerClient(containerName);

            if (!containerClient.exists()) {
                containerClient.create();
                log.info("Created blob container: {}", containerName);
            }
        } catch (Exception e) {
            log.error("Failed to initialize blob storage: {}", e.getMessage());
        }
    }

    /**
     * Upload an image to Azure Blob Storage
     * @param file The image file to upload
     * @param userId The user ID (for organizing files)
     * @param listingId The listing ID (for organizing files)
     * @return The public URL of the uploaded image
     */
    public String uploadImage(MultipartFile file, String userId, String listingId) {
        try {
            // Compress the image
            byte[] compressedImage = imageCompressor.compressImage(file);

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String filename = String.format("%s/%s/%s_%s%s",
                    userId,
                    listingId,
                    System.currentTimeMillis(),
                    UUID.randomUUID().toString().substring(0, 8),
                    extension);

            // Upload to blob storage
            BlobClient blobClient = containerClient.getBlobClient(filename);

            // Set content type
            BlobHttpHeaders headers = new BlobHttpHeaders()
                    .setContentType(file.getContentType());

            blobClient.upload(new ByteArrayInputStream(compressedImage), compressedImage.length, true);
            blobClient.setHttpHeaders(headers);

            String imageUrl = blobClient.getBlobUrl();
            log.info("Image uploaded successfully: {}", imageUrl);

            return imageUrl;

        } catch (IOException e) {
            log.error("Failed to upload image: {}", e.getMessage());
            throw new BadRequestException("Failed to upload image: " + e.getMessage());
        }
    }

    /**
     * Delete an image from Azure Blob Storage
     * @param imageUrl The URL of the image to delete
     */
    public void deleteImage(String imageUrl) {
        try {
            // Extract blob name from URL
            String blobName = extractBlobNameFromUrl(imageUrl);

            if (blobName != null) {
                BlobClient blobClient = containerClient.getBlobClient(blobName);
                if (blobClient.exists()) {
                    blobClient.delete();
                    log.info("Image deleted successfully: {}", imageUrl);
                }
            }
        } catch (Exception e) {
            log.error("Failed to delete image: {}", e.getMessage());
            // Don't throw exception, just log the error
        }
    }

    /**
     * Delete multiple images from Azure Blob Storage
     * @param imageUrls The URLs of the images to delete
     */
    public void deleteImages(java.util.List<String> imageUrls) {
        if (imageUrls != null && !imageUrls.isEmpty()) {
            imageUrls.forEach(this::deleteImage);
        }
    }

    private String extractBlobNameFromUrl(String imageUrl) {
        try {
            // Extract the blob name from the full URL
            // URL format: https://<account>.blob.core.windows.net/<container>/<blobname>
            String[] parts = imageUrl.split(containerName + "/");
            if (parts.length > 1) {
                return parts[1];
            }
        } catch (Exception e) {
            log.error("Failed to extract blob name from URL: {}", imageUrl);
        }
        return null;
    }
}

