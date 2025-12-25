package com.vaultedge.securefileapi.service;

import com.vaultedge.securefileapi.model.FileMetadata;
import org.springframework.web.multipart.MultipartFile;

/**
 * Interface for the service that handles the core logic of file uploading and downloading.
 */
public interface FileStorageService {

    /**
     * Processes and stores an uploaded file.
     *
     * @param file The multipart file to upload.
     * @param ownerId The unique identifier of the user who owns the file.
     * @return A FileMetadata object containing the details of the stored file.
     */
    FileMetadata upload(MultipartFile file, String ownerId);

    /**
     * Creates a secure download link for a file after verifying ownership.
     *
     * @param fileId The ID of the file to download.
     * @param requestOwnerId The ID of the user requesting the download.
     * @return A string containing the full URL with a SAS token.
     * @throws java.nio.file.AccessDeniedException if the requestor is not the owner.
     * @throws java.io.FileNotFoundException if the file does not exist.
     */
    String createDownloadLink(String fileId, String requestOwnerId) throws Exception;
}
