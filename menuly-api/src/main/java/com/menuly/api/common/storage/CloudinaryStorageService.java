package com.menuly.api.common.storage;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(value = "storage.provider", havingValue = "cloudinary")
public class CloudinaryStorageService implements StorageService {

    private final Cloudinary cloudinary;

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        log.info("Uploading file: {} to Cloudinary folder: {}", file.getOriginalFilename(), folder);
        try {
            Map<?, ?> params = ObjectUtils.asMap(
                    "folder", folder,
                    "use_filename", true,
                    "unique_filename", true
            );
            Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), params);
            String secureUrl = uploadResult.get("secure_url").toString();
            log.info("Successfully uploaded file. Secure URL: {}", secureUrl);
            return secureUrl;
        } catch (IOException e) {
            log.error("Cloudinary upload failed", e);
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        log.info("Deleting file from Cloudinary: {}", fileUrl);
        String publicId = extractPublicId(fileUrl);
        if (publicId == null) {
            log.warn("Could not extract public ID from URL: {}. Deletion skipped.", fileUrl);
            return;
        }
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            log.info("Cloudinary delete result for {}: {}", publicId, result);
        } catch (IOException e) {
            log.error("Cloudinary delete failed for publicId: {}", publicId, e);
        }
    }

    private String extractPublicId(String url) {
        if (url == null || !url.contains("/image/upload/")) {
            return null;
        }
        try {
            String sub = url.substring(url.indexOf("/image/upload/") + "/image/upload/".length());
            // Remove version part e.g. "v12345678/" if exists
            if (sub.startsWith("v") && sub.indexOf('/') > 0 && Character.isDigit(sub.charAt(1))) {
                sub = sub.substring(sub.indexOf('/') + 1);
            }
            // Remove extension
            int dotIdx = sub.lastIndexOf('.');
            if (dotIdx > 0) {
                sub = sub.substring(0, dotIdx);
            }
            return sub;
        } catch (Exception e) {
            log.error("Failed to extract public ID from URL: {}", url, e);
            return null;
        }
    }
}
