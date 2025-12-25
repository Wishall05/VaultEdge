package com.vaultedge.securefileapi.controller;

import com.vaultedge.securefileapi.dto.DownloadResponse;
import com.vaultedge.securefileapi.dto.UploadResponse;
import com.vaultedge.securefileapi.model.FileMetadata;
import com.vaultedge.securefileapi.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;

/**
 * REST controller for handling file-related operations.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    /**
     * Handles the multipart file upload request.
     * The owner of the file is identified by the 'X-RapidAPI-User' header.
     *
     * @param file The multipart file being uploaded.
     * @param ownerId The ID of the user, injected from the request header.
     * @return An UploadResponse containing details of the uploaded file.
     */
    @PostMapping("/secure-upload")
    public UploadResponse uploadFile(@RequestParam("file") MultipartFile file,
                                     @RequestHeader("X-RapidAPI-User") String ownerId) {

        // Delegate the core upload logic to the storage service.
        FileMetadata metadata = fileStorageService.upload(file, ownerId);

        // Generate a secure, time-limited SAS download URL using the authoritative method.
        String downloadUrl;
        try {
            // Since we just created the file, we are the owner. This should never fail.
            downloadUrl = fileStorageService.createDownloadLink(metadata.getRowKey(), ownerId);
        } catch (Exception e) {
            // If this happens, it's a critical internal error.
            throw new IllegalStateException("Failed to create download link for a newly uploaded file.", e);
        }

        // The expiry time matches the SAS token duration (15 minutes).
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(15);

        // Transform the internal FileMetadata object into the public UploadResponse DTO.
        return new UploadResponse(
                metadata.getRowKey(), // The fileId
                downloadUrl,
                metadata.getChecksum(),
                expiresAt
        );
    }

    /**
     * Generates a secure, time-limited download URL for a given file ID.
     *
     * @param fileId The ID of the file.
     * @param ownerId The ID of the user requesting the download.
     * @return A DownloadResponse containing the secure URL.
     * @throws Exception if the file is not found or the user is not the owner.
     */
    @GetMapping("/files/{fileId}/download-url")
    public DownloadResponse getDownloadUrl(@PathVariable String fileId,
                                           @RequestHeader("X-RapidAPI-User") String ownerId) throws Exception {

        String downloadUrl = fileStorageService.createDownloadLink(fileId, ownerId);
        OffsetDateTime expiresAt = OffsetDateTime.now().plusMinutes(15);

        return new DownloadResponse(fileId, downloadUrl, expiresAt);
    }
}
