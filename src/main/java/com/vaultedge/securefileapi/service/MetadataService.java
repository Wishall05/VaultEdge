package com.vaultedge.securefileapi.service;

import com.azure.data.tables.TableClient;
import com.azure.data.tables.models.ListEntitiesOptions;
import com.azure.data.tables.models.TableEntity;
import com.vaultedge.securefileapi.model.FileMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service responsible for interacting with Azure Table Storage for file metadata.
 */
@Service
@RequiredArgsConstructor // Lombok annotation to create a constructor for final fields.
public class MetadataService {

    private final TableClient tableClient;

    /**
     * Saves or updates the metadata for a file in Azure Table Storage.
     *
     * @param metadata The FileMetadata object to save.
     */
    public void save(FileMetadata metadata) {
        TableEntity entity = new TableEntity(metadata.getPartitionKey(), metadata.getRowKey())
                .setProperties(convertMetadataToProperties(metadata));
        tableClient.upsertEntity(entity);
    }

    /**
     * Finds a file's metadata by its owner ID (partition key) and file ID (row key).
     *
     * @param ownerId The ID of the owner.
     * @param fileId  The unique ID of the file.
     * @return An Optional containing the FileMetadata if found, otherwise an empty Optional.
     */
    public Optional<FileMetadata> findById(String ownerId, String fileId) {
        try {
            TableEntity entity = tableClient.getEntity(ownerId, fileId);
            return Optional.of(convertTableEntityToMetadata(entity));
        } catch (Exception e) {
            // The Azure SDK throws an exception if the entity is not found.
            // We catch it and return an empty Optional, which is a cleaner approach for our service layer.
            return Optional.empty();
        }
    }

    /**
     * Finds a file's metadata by its file ID (row key).
     * Note: This performs a table scan or secondary index lookup which is less efficient than findById(ownerId, fileId).
     *
     * @param fileId The unique ID of the file.
     * @return An Optional containing the FileMetadata if found, otherwise an empty Optional.
     */
    public Optional<FileMetadata> findByFileId(String fileId) {
        ListEntitiesOptions options = new ListEntitiesOptions()
                .setFilter(String.format("RowKey eq '%s'", fileId));

        return tableClient.listEntities(options, null, null)
                .stream()
                .findFirst()
                .map(this::convertTableEntityToMetadata);
    }

    private Map<String, Object> convertMetadataToProperties(FileMetadata metadata) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("fileName", metadata.getFileName());
        properties.put("contentType", metadata.getContentType());
        properties.put("fileSize", metadata.getFileSize());
        properties.put("checksum", metadata.getChecksum());
        properties.put("uploadTimestamp", metadata.getUploadTimestamp().toString());
        properties.put("blobPath", metadata.getBlobPath());
        return properties;
    }

    /**
     * Converts a TableEntity object from the Azure SDK into our application's FileMetadata POJO.
     *
     * @param entity The TableEntity to convert.
     * @return A populated FileMetadata object.
     */
    private FileMetadata convertTableEntityToMetadata(TableEntity entity) {
        FileMetadata metadata = new FileMetadata(entity.getPartitionKey(), entity.getRowKey());
        Map<String, Object> props = entity.getProperties();
        metadata.setFileName((String) props.get("fileName"));
        metadata.setContentType((String) props.get("contentType"));
        metadata.setFileSize((Long) props.get("fileSize"));
        metadata.setChecksum((String) props.get("checksum"));
        // The timestamp is stored as a string, so we parse it back to an OffsetDateTime.
        metadata.setUploadTimestamp(OffsetDateTime.parse((String) props.get("uploadTimestamp")));
        metadata.setBlobPath((String) props.get("blobPath"));
        return metadata;
    }
}
