package com.tnt.tenantmanagementsystem.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    /**
     * Upload image to Cloudinary
     * @param file - MultipartFile to upload
     * @param folder - Folder name in Cloudinary (e.g., "properties", "tenants", "maintenance")
     * @return URL of the uploaded image
     */
    public String uploadImage(MultipartFile file, String folder) {
        try {
            if (file == null || file.isEmpty()) {
                log.warn("Attempted to upload null or empty file");
                return null;
            }

            // Generate unique public ID
            String publicId = folder + "/" + UUID.randomUUID().toString();

            // Upload options
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                    "public_id", publicId,
                    "folder", folder,
                    "resource_type", "auto",
                    "quality", "auto",
                    "fetch_format", "auto"
            );

            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), uploadParams);
            String imageUrl = (String) uploadResult.get("secure_url");

            log.info("Image uploaded successfully to Cloudinary: {}", imageUrl);
            return imageUrl;

        } catch (IOException e) {
            log.error("Error uploading image to Cloudinary", e);
            throw new RuntimeException("Failed to upload image: " + e.getMessage());
        }
    }

    /**
     * Delete image from Cloudinary
     * @param imageUrl - URL of the image to delete
     * @return true if deleted successfully
     */
    public boolean deleteImage(String imageUrl) {
        try {
            if (imageUrl == null || imageUrl.isEmpty()) {
                return false;
            }

            // Extract public ID from URL
            String publicId = extractPublicIdFromUrl(imageUrl);
            if (publicId == null) {
                log.warn("Could not extract public ID from URL: {}", imageUrl);
                return false;
            }

            Map result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            String resultStatus = (String) result.get("result");

            log.info("Image deletion result for {}: {}", publicId, resultStatus);
            return "ok".equals(resultStatus);

        } catch (IOException e) {
            log.error("Error deleting image from Cloudinary", e);
            return false;
        }
    }

    /**
     * Extract public ID from Cloudinary URL
     * @param imageUrl - Cloudinary image URL
     * @return public ID or null if cannot extract
     */
    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            // URL format: https://res.cloudinary.com/{cloud_name}/image/upload/v{version}/{public_id}.{format}
            // or: https://res.cloudinary.com/{cloud_name}/image/upload/{public_id}.{format}

            if (!imageUrl.contains("cloudinary.com")) {
                return null;
            }

            // Split by "upload/"
            String[] parts = imageUrl.split("/upload/");
            if (parts.length < 2) {
                return null;
            }

            // Get the part after "upload/"
            String afterUpload = parts[1];

            // Remove version if present (v followed by numbers and /)
            afterUpload = afterUpload.replaceFirst("v\\d+/", "");

            // Remove file extension
            int lastDotIndex = afterUpload.lastIndexOf('.');
            if (lastDotIndex > 0) {
                afterUpload = afterUpload.substring(0, lastDotIndex);
            }

            return afterUpload;

        } catch (Exception e) {
            log.error("Error extracting public ID from URL: {}", imageUrl, e);
            return null;
        }
    }

    /**
     * Update image - delete old and upload new
     * @param oldImageUrl - URL of old image to delete
     * @param newFile - New file to upload
     * @param folder - Folder name in Cloudinary
     * @return URL of the new uploaded image
     */
    public String updateImage(String oldImageUrl, MultipartFile newFile, String folder) {
        // Delete old image if exists
        if (oldImageUrl != null && !oldImageUrl.isEmpty()) {
            deleteImage(oldImageUrl);
        }

        // Upload new image
        return uploadImage(newFile, folder);
    }
}

