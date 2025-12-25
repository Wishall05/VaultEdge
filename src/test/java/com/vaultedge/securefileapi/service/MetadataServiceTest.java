package com.vaultedge.securefileapi.service;

import com.azure.core.http.rest.PagedIterable;
import com.azure.data.tables.TableClient;
import com.azure.data.tables.models.ListEntitiesOptions;
import com.azure.data.tables.models.TableEntity;
import com.vaultedge.securefileapi.model.FileMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetadataServiceTest {

    @Mock
    private TableClient tableClient;

    @InjectMocks
    private MetadataService metadataService;

    @Test
    @DisplayName("findByFileId should return metadata when entity is found")
    void givenEntityExists_whenFindByFileId_thenReturnsMetadata() {
        // ARRANGE
        String fileId = "test-file-id";
        String ownerId = "test-owner-id";
        TableEntity mockEntity = new TableEntity(ownerId, fileId)
                .setProperties(Map.of(
                        "fileName", "test.txt",
                        "contentType", "text/plain",
                        "fileSize", 123L,
                        "checksum", "abc",
                        "uploadTimestamp", OffsetDateTime.now().toString(),
                        "blobPath", "http://localhost/blob"
                ));

        PagedIterable<TableEntity> mockIterable = mock(PagedIterable.class);
        when(mockIterable.stream()).thenReturn(Stream.of(mockEntity)); // Mock the stream() method
        when(tableClient.listEntities(any(ListEntitiesOptions.class), isNull(), isNull())).thenReturn(mockIterable);

        // ACT
        Optional<FileMetadata> result = metadataService.findByFileId(fileId);

        // ASSERT
        assertThat(result).isPresent();
        assertThat(result.get().getRowKey()).isEqualTo(fileId);
        assertThat(result.get().getPartitionKey()).isEqualTo(ownerId);
    }

    @Test
    @DisplayName("findByFileId should return empty when entity is not found")
    void givenEntityDoesNotExist_whenFindByFileId_thenReturnsEmpty() {
        // ARRANGE
        PagedIterable<TableEntity> mockIterable = mock(PagedIterable.class);
        when(mockIterable.stream()).thenReturn(Stream.empty()); // Mock the stream() method to return an empty stream
        when(tableClient.listEntities(any(ListEntitiesOptions.class), isNull(), isNull())).thenReturn(mockIterable);

        // ACT
        Optional<FileMetadata> result = metadataService.findByFileId("non-existent-id");

        // ASSERT
        assertThat(result).isNotPresent();
    }
}
