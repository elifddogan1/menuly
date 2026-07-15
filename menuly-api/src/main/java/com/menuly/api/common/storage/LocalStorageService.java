package com.menuly.api.common.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Service
@ConditionalOnProperty(value = "storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    @Value("${storage.local.upload-dir:uploads}")
    private String uploadDir;

    @Value("${storage.local.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        log.info("Uploading file: {} to Local Directory: {}/{}", file.getOriginalFilename(), uploadDir, folder);
        try {
            Path targetDir = Paths.get(uploadDir, folder).toAbsolutePath().normalize();
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            String originalFileName = file.getOriginalFilename();
            String extension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }

            String newFileName = UUID.randomUUID().toString() + extension;
            Path targetPath = targetDir.resolve(newFileName);
            Files.copy(file.getInputStream(), targetPath);

            String relativeUrl = "/uploads/" + folder + "/" + newFileName;
            log.info("Successfully uploaded file locally. URL: {}{}", baseUrl, relativeUrl);
            return baseUrl + relativeUrl;
        } catch (IOException e) {
            log.error("Local upload failed", e);
            throw new RuntimeException("Failed to upload image locally", e);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        log.info("Deleting file locally: {}", fileUrl);
        if (fileUrl == null || !fileUrl.contains("/uploads/")) {
            return;
        }
        try {
            String relativePath = fileUrl.substring(fileUrl.indexOf("/uploads/") + "/uploads/".length());
            Path targetPath = Paths.get(uploadDir, relativePath).toAbsolutePath().normalize();
            if (Files.exists(targetPath)) {
                Files.delete(targetPath);
                log.info("Successfully deleted file: {}", targetPath);
            }
        } catch (IOException e) {
            log.error("Failed to delete local file: {}", fileUrl, e);
        }
    }
}
