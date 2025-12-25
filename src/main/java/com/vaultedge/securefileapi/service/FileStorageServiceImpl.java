package com.vaultedge.securefileapi.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import com.vaultedge.securefileapi.model.FileMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final BlobContainerClient blobContainerClient;
    private final MetadataService metadataService;
    private final FileValidationService fileValidationService;

    @Override
    public FileMetadata upload(MultipartFile file, String ownerId) {
        // 0. Validate the file
        fileValidationService.validate(file);

        String fileId = UUID.randomUUID().toString();
        
        try {
            // 1. Get the client ONCE
            BlobClient blobClient = blobContainerClient.getBlobClient(fileId);

            // 2. Prepare for checksum calculation and upload
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream inputStream = file.getInputStream();
                 DigestInputStream digestInputStream = new DigestInputStream(inputStream, md)) {
                blobClient.upload(digestInputStream, file.getSize());
            }

            // 3. Finalize the checksum
            String checksum = bytesToHex(md.digest());

            // 4. Create and save metadata
            FileMetadata metadata = new FileMetadata(ownerId, fileId);
            metadata.setFileName(file.getOriginalFilename());
            metadata.setContentType(file.getContentType());
            metadata.setFileSize(file.getSize());
            metadata.setChecksum(checksum);
            metadata.setUploadTimestamp(OffsetDateTime.now());
            metadata.setBlobPath(blobClient.getBlobUrl()); // Reuse the client

            metadataService.save(metadata);

            return metadata;

        } catch (IOException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    @Override
    public String createDownloadLink(String fileId, String requestOwnerId) throws AccessDeniedException, FileNotFoundException {
        // 1. Find the file metadata
        FileMetadata metadata = metadataService.findByFileId(fileId)
                .orElseThrow(() -> new FileNotFoundException("File not found with id: " + fileId));

        // 2. Verify ownership
        if (!metadata.getPartitionKey().equals(requestOwnerId)) {
            throw new AccessDeniedException("User does not have permission to access this file.");
        }

        // 3. Generate the SAS URL
        return generatePrivateDownloadUrl(fileId);
    }

    private String generatePrivateDownloadUrl(String fileId) {
        BlobClient blobClient = blobContainerClient.getBlobClient(fileId);

        // Define the permissions: Read only
        BlobSasPermission blobSasPermission = new BlobSasPermission().setReadPermission(true);

        // Define the expiration time: 15 minutes from now
        OffsetDateTime expiryTime = OffsetDateTime.now().plusMinutes(15);

        // Create the SAS signature values
        BlobServiceSasSignatureValues sasValues = new BlobServiceSasSignatureValues(expiryTime, blobSasPermission)
                .setStartTime(OffsetDateTime.now().minusMinutes(1)); // Start slightly in the past to avoid clock skew issues

        // Generate the SAS token
        String sasToken = blobClient.generateSas(sasValues);

        // Return the full URL with the SAS token
        return blobClient.getBlobUrl() + "?" + sasToken;
    }

    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
