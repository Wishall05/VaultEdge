package com.vaultedge.securefileapi.controller;

import com.vaultedge.securefileapi.config.WebConfig;
import com.vaultedge.securefileapi.model.FileMetadata;
import com.vaultedge.securefileapi.security.RapidApiSecretInterceptor;
import com.vaultedge.securefileapi.service.FileStorageService;
import com.vaultedge.securefileapi.service.MetadataService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the FileController.
 * Uses @WebMvcTest to test the controller layer in isolation.
 */
@WebMvcTest(FileController.class)
@Import({WebConfig.class, RapidApiSecretInterceptor.class}) // Import the security config and interceptor
@TestPropertySource(properties = "rapidapi.proxy.secret=test-secret") // Set the secret for testing
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MetadataService metadataService;

    @MockBean
    private FileStorageService fileStorageService;

    @Test
    @DisplayName("POST /api/v1/secure-upload should call the storage service and return the correct response")
    void givenUploadRequest_whenUploadFile_thenCallsStorageServiceAndReturnsCorrectData() throws Exception {
        // ARRANGE
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "test.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "This is a test file.".getBytes()
        );

        String fileId = UUID.randomUUID().toString();
        String ownerId = "test-owner";
        FileMetadata mockMetadata = new FileMetadata(ownerId, fileId);
        mockMetadata.setChecksum("sha256-mock-checksum");

        // Mock the behavior of our new FileStorageService.
        when(fileStorageService.upload(any(), anyString())).thenReturn(mockMetadata);

        // Mock the download URL generation
        String mockDownloadUrl = "https://example.com/download/" + fileId + "?sasToken=abc";
        when(fileStorageService.createDownloadLink(fileId, ownerId)).thenReturn(mockDownloadUrl);

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/secure-upload")
                        .file(mockFile)
                        .header("X-RapidAPI-User", ownerId)
                        .header("X-RapidAPI-Proxy-Secret", "test-secret")) // Add the required secret header
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileId").value(fileId))
                .andExpect(jsonPath("$.checksum").value("sha256-mock-checksum"))
                .andExpect(jsonPath("$.downloadUrl").value(mockDownloadUrl));
    }

    @Test
    @DisplayName("GET /api/v1/files/{fileId}/download-url should return 200 OK for valid request")
    void givenValidRequest_whenGetDownloadUrl_thenReturns200() throws Exception {
        // ARRANGE
        String fileId = "test-file-id";
        String ownerId = "test-owner";
        String sasUrl = "https://example.com/download/test-file-id?sas=123";
        when(fileStorageService.createDownloadLink(fileId, ownerId)).thenReturn(sasUrl);

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/files/{fileId}/download-url", fileId)
                        .header("X-RapidAPI-User", ownerId)
                        .header("X-RapidAPI-Proxy-Secret", "test-secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileId").value(fileId))
                .andExpect(jsonPath("$.downloadUrl").value(sasUrl));
    }

    @Test
    @DisplayName("GET /api/v1/files/{fileId}/download-url should return 404 with error details for non-existent file")
    void givenNonExistentFile_whenGetDownloadUrl_thenReturns404() throws Exception {
        // ARRANGE
        String fileId = "not-found-id";
        String ownerId = "test-owner";
        when(fileStorageService.createDownloadLink(fileId, ownerId)).thenThrow(new FileNotFoundException("File not found"));

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/files/{fileId}/download-url", fileId)
                        .header("X-RapidAPI-User", ownerId)
                        .header("X-RapidAPI-Proxy-Secret", "test-secret"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.errorCode").value("FILE_001"))
                .andExpect(jsonPath("$.message").value("File not found"))
                .andExpect(jsonPath("$.path").value("/api/v1/files/" + fileId + "/download-url"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("GET /api/v1/files/{fileId}/download-url should return 403 with error details for wrong owner")
    void givenWrongOwner_whenGetDownloadUrl_thenReturns403() throws Exception {
        // ARRANGE
        String fileId = "test-file-id";
        String ownerId = "test-owner";
        when(fileStorageService.createDownloadLink(fileId, ownerId)).thenThrow(new AccessDeniedException("Access denied"));

        // ACT & ASSERT
        mockMvc.perform(get("/api/v1/files/{fileId}/download-url", fileId)
                        .header("X-RapidAPI-User", ownerId)
                        .header("X-RapidAPI-Proxy-Secret", "test-secret"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.errorCode").value("AUTH_001"))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.path").value("/api/v1/files/" + fileId + "/download-url"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("POST /api/v1/secure-upload should return 400 with error details for invalid file")
    void givenInvalidFile_whenUploadFile_thenReturns400() throws Exception {
        // ARRANGE
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "test.pdf",
                MediaType.APPLICATION_PDF_VALUE,
                "This is a test file.".getBytes()
        );
        String ownerId = "test-owner";
        when(fileStorageService.upload(any(), anyString())).thenThrow(new IllegalArgumentException("Invalid file type"));

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/secure-upload")
                        .file(mockFile)
                        .header("X-RapidAPI-User", ownerId)
                        .header("X-RapidAPI-Proxy-Secret", "test-secret"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.errorCode").value("VAL_001"))
                .andExpect(jsonPath("$.message").value("Invalid file type"))
                .andExpect(jsonPath("$.path").value("/api/v1/secure-upload"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
