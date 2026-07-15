package com.menuly.api.common.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    /**
     * Uploads a file to the storage provider (Cloudinary or local directory).
     *
     * @param file   the multipart file to upload
     * @param folder the target folder/directory
     * @return the secure public URL of the uploaded file
     */
    String uploadFile(MultipartFile file, String folder);

    /**
     * Deletes a file from the storage provider.
     *
     * @param fileUrl the public URL of the file to delete
     */
    void deleteFile(String fileUrl);
}
