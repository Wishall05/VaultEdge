package com.vaultedge.securefileapi.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Represents the metadata for a file stored in Azure Table Storage.
 * This is a Plain Old Java Object (POJO) used throughout the application.
 * The fields are named to align with the properties of an Azure TableEntity.
 */
@Data // Lombok annotation to generate getters, setters, equals, hashCode, and toString methods.
@NoArgsConstructor // Lombok annotation to generate a no-argument constructor, required for some frameworks.
public class FileMetadata {

    /**
     * The partition key for the table entity. In our design, this is the owner's ID.
     */
    private String partitionKey;

    /**
     * The row key for the table entity. In our design, this is the unique file ID (UUID).
     */
    private String rowKey;

    // --- Additional properties for the entity ---

    private String fileName;
    private String contentType;
    private Long fileSize;
    private String checksum;
    private OffsetDateTime uploadTimestamp;
    private String blobPath;

    /**
     * Convenience constructor to set the mandatory partition and row keys.
     * @param ownerId The ID of the user who owns the file.
     * @param fileId The unique ID for the file.
     */
    public FileMetadata(String ownerId, String fileId) {
        this.partitionKey = ownerId;
        this.rowKey = fileId;
    }
}
