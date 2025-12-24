package id.harissabil.locapan_backend.util;

import id.harissabil.locapan_backend.exception.BadRequestException;
import lombok.extern.slf4j.Slf4j;
import org.imgscalr.Scalr;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
@Slf4j
public class ImageCompressor {

    private static final List<String> ALLOWED_FORMATS = Arrays.asList("jpg", "jpeg", "png", "webp");
    private static final int MAX_WIDTH = 800;
    private static final int MAX_HEIGHT = 800;
    private static final int THUMBNAIL_SIZE = 200;
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final float COMPRESSION_QUALITY = 0.85f;

    public byte[] compressImage(MultipartFile file) throws IOException {
        validateImage(file);

        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new BadRequestException("Could not read image file");
        }

        BufferedImage resizedImage = resizeImage(originalImage, MAX_WIDTH, MAX_HEIGHT);
        return convertToByteArray(resizedImage, getFormat(Objects.requireNonNull(file.getOriginalFilename())));
    }

    public byte[] createThumbnail(MultipartFile file) throws IOException {
        validateImage(file);

        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new BadRequestException("Could not read image file");
        }

        BufferedImage thumbnail = Scalr.resize(originalImage,
                Scalr.Method.QUALITY,
                Scalr.Mode.FIT_TO_WIDTH,
                THUMBNAIL_SIZE,
                THUMBNAIL_SIZE,
                Scalr.OP_ANTIALIAS);

        return convertToByteArray(thumbnail, getFormat(Objects.requireNonNull(file.getOriginalFilename())));
    }

    public byte[] compressImageFromBytes(byte[] imageBytes, String format) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (originalImage == null) {
            throw new BadRequestException("Could not read image data");
        }

        BufferedImage resizedImage = resizeImage(originalImage, MAX_WIDTH, MAX_HEIGHT);
        return convertToByteArray(resizedImage, format);
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int maxWidth, int maxHeight) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        if (originalWidth <= maxWidth && originalHeight <= maxHeight) {
            return originalImage;
        }

        return Scalr.resize(originalImage,
                Scalr.Method.QUALITY,
                Scalr.Mode.AUTOMATIC,
                maxWidth,
                maxHeight,
                Scalr.OP_ANTIALIAS);
    }

    private byte[] convertToByteArray(BufferedImage image, String format) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        // Convert to JPEG for better compression if format is not explicitly PNG or WebP
        String outputFormat = format.toLowerCase();
        if (!outputFormat.equals("png") && !outputFormat.equals("webp")) {
            outputFormat = "jpg";
        }

        ImageIO.write(image, outputFormat, outputStream);
        return outputStream.toByteArray();
    }

    private void validateImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Image file is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("Image file size exceeds maximum allowed size of 10MB");
        }

        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new BadRequestException("Invalid file name");
        }

        String format = getFormat(filename);
        if (!ALLOWED_FORMATS.contains(format.toLowerCase())) {
            throw new BadRequestException("Invalid image format. Allowed formats: " + String.join(", ", ALLOWED_FORMATS));
        }
    }

    private String getFormat(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        throw new BadRequestException("Could not determine file format");
    }
}

