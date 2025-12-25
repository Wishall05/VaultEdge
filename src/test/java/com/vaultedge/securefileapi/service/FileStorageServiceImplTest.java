package com.vaultedge.securefileapi.service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import com.vaultedge.securefileapi.model.FileMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AccessDeniedException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceImplTest {

    @Mock
    private BlobContainerClient blobContainerClient;

    @Mock
    private MetadataService metadataService;

    @Mock
    private FileValidationService fileValidationService;

    @InjectMocks
    private FileStorageServiceImpl fileStorageService;

    private MockMultipartFile mockFile;

    @BeforeEach
    void setUp() {
        mockFile = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                "This is a test file.".getBytes()
        );
    }

    @Test
    @DisplayName("When upload is successful, it should validate file, upload blob and save metadata")
    void givenValidFile_whenUpload_thenValidatesAndUploads() throws IOException {
        // ARRANGE
        BlobClient localBlobClient = mock(BlobClient.class);
        when(blobContainerClient.getBlobClient(anyString())).thenReturn(localBlobClient);

        // Simulate the upload consuming the stream
        doAnswer(invocation -> {
            invocation.getArgument(0, InputStream.class).readAllBytes();
            return null;
        }).when(localBlobClient).upload(any(InputStream.class), anyLong());

        String ownerId = "owner123";
        ArgumentCaptor<FileMetadata> metadataCaptor = ArgumentCaptor.forClass(FileMetadata.class);

        // ACT
        FileMetadata result = fileStorageService.upload(mockFile, ownerId);

        // ASSERT
        verify(fileValidationService).validate(mockFile); // Verify validation is called
        verify(localBlobClient).upload(any(InputStream.class), eq(mockFile.getSize()));
        verify(metadataService).save(metadataCaptor.capture());
        FileMetadata savedMetadata = metadataCaptor.getValue();

        assertThat(result).isNotNull();
        assertThat(savedMetadata.getPartitionKey()).isEqualTo(ownerId);
        assertThat(savedMetadata.getChecksum()).isNotBlank();
    }

    @Test
    @DisplayName("When validation fails, it should throw exception and not upload")
    void givenInvalidFile_whenUpload_thenThrowsExceptionAndDoesNotUpload() {
        // ARRANGE
        doThrow(new IllegalArgumentException("Invalid file")).when(fileValidationService).validate(any());

        // ACT & ASSERT
        assertThrows(IllegalArgumentException.class, () -> {
            fileStorageService.upload(mockFile, "owner123");
        });

        verify(blobContainerClient, never()).getBlobClient(anyString());
        verify(metadataService, never()).save(any(FileMetadata.class));
    }

    @Test
    @DisplayName("When a file is uploaded, the SHA-256 checksum should be calculated correctly")
    void givenValidFile_whenUpload_thenChecksumIsCorrect() throws IOException {
        // ARRANGE
        BlobClient localBlobClient = mock(BlobClient.class);
        when(blobContainerClient.getBlobClient(anyString())).thenReturn(localBlobClient);

        // Simulate the upload consuming the stream
        doAnswer(invocation -> {
            invocation.getArgument(0, InputStream.class).readAllBytes();
            return null;
        }).when(localBlobClient).upload(any(InputStream.class), anyLong());

        String expectedChecksum = "f29bc64a9d3732b4b9035125fdb3285f5b6455778edca72414671e0ca3b2e0de";
        ArgumentCaptor<FileMetadata> metadataCaptor = ArgumentCaptor.forClass(FileMetadata.class);

        // ACT
        fileStorageService.upload(mockFile, "owner123");

        // ASSERT
        verify(metadataService).save(metadataCaptor.capture());
        FileMetadata savedMetadata = metadataCaptor.getValue();
        assertThat(savedMetadata.getChecksum()).isEqualTo(expectedChecksum);
    }

    @Test
    @DisplayName("When blob upload fails, it should throw an exception and not save any metadata")
    void givenBlobUploadFails_whenUpload_thenThrowsExceptionAndDoesNotSaveMetadata() {
        // ARRANGE
        BlobClient localBlobClient = mock(BlobClient.class);
        when(blobContainerClient.getBlobClient(anyString())).thenReturn(localBlobClient);
        doThrow(new RuntimeException("Blob upload failed")).when(localBlobClient).upload(any(InputStream.class), anyLong());

        // ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            fileStorageService.upload(mockFile, "owner123");
        });

        verify(metadataService, never()).save(any(FileMetadata.class));
    }

    @Test
    @DisplayName("createDownloadLink should throw FileNotFoundException if metadata not found")
    void givenNoMetadata_whenCreateDownloadLink_thenThrowsFileNotFoundException() {
        // ARRANGE
        when(metadataService.findByFileId(anyString())).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(FileNotFoundException.class, () -> {
            fileStorageService.createDownloadLink("non-existent-id", "any-owner");
        });
    }

    @Test
    @DisplayName("createDownloadLink should throw AccessDeniedException if owner does not match")
    void givenWrongOwner_whenCreateDownloadLink_thenThrowsAccessDeniedException() {
        // ARRANGE
        String fileId = "test-file-id";
        String actualOwner = "owner-1";
        String requestor = "owner-2";
        FileMetadata metadata = new FileMetadata(actualOwner, fileId);
        when(metadataService.findByFileId(fileId)).thenReturn(Optional.of(metadata));

        // ACT & ASSERT
        assertThrows(AccessDeniedException.class, () -> {
            fileStorageService.createDownloadLink(fileId, requestor);
        });
    }

    @Test
    @DisplayName("createDownloadLink should return SAS URL if owner matches")
    void givenCorrectOwner_whenCreateDownloadLink_thenReturnsSasUrl() throws Exception {
        // ARRANGE
        String fileId = "test-file-id";
        String owner = "owner-1";
        FileMetadata metadata = new FileMetadata(owner, fileId);
        when(metadataService.findByFileId(fileId)).thenReturn(Optional.of(metadata));

        String blobUrl = "https://storage.blob.core.windows.net/container/test-file-id";
        String sasToken = "sas-token";
        BlobClient localBlobClient = mock(BlobClient.class);
        when(blobContainerClient.getBlobClient(fileId)).thenReturn(localBlobClient);
        when(localBlobClient.getBlobUrl()).thenReturn(blobUrl);
        when(localBlobClient.generateSas(any(BlobServiceSasSignatureValues.class))).thenReturn(sasToken);

        // ACT
        String result = fileStorageService.createDownloadLink(fileId, owner);

        // ASSERT
        assertThat(result).isEqualTo(blobUrl + "?" + sasToken);
    }
}
