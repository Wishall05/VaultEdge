package com.vaultedge.securefileapi.controller;

import com.azure.core.http.rest.PagedIterable;
import com.azure.data.tables.TableClient;
import com.azure.data.tables.models.ListEntitiesOptions;
import com.azure.data.tables.models.TableEntity;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.InputStream;
import java.util.Random;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "rapidapi.proxy.secret=it-secret",
        "azure.storage.connection-string=DefaultEndpointsProtocol=https;AccountName=test;AccountKey=test;EndpointSuffix=core.windows.net",
        "azure.storage.blob-container-name=test-container",
        "azure.storage.table-name=test-table"
})
public class FileControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BlobContainerClient blobContainerClient;

    @MockBean
    private TableClient tableClient;

    @BeforeEach
    void setUp() {
        // Mock the behavior of the Azure clients
        BlobClient blobClient = mock(BlobClient.class);
        when(blobContainerClient.getBlobClient(anyString())).thenReturn(blobClient);
        when(blobClient.getBlobUrl()).thenReturn("https://test.blob.core.windows.net/test-container/mock-file");
        when(blobClient.generateSas(any(BlobServiceSasSignatureValues.class))).thenReturn("sas-token");

        // Simulate the upload consuming the stream
        doAnswer(invocation -> {
            invocation.getArgument(0, InputStream.class).readAllBytes();
            return null;
        }).when(blobClient).upload(any(InputStream.class), anyLong());
    }

    @Test
    @DisplayName("POST /api/v1/secure-upload (Happy Path) should return 200 OK")
    void givenValidRequest_whenUploadFile_thenReturns200() throws Exception {
        // ARRANGE
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "test.txt",
                MediaType.TEXT_PLAIN_VALUE,
                "This is a test file.".getBytes()
        );

        // Capture the entity that is "saved"
        ArgumentCaptor<TableEntity> entityCaptor = ArgumentCaptor.forClass(TableEntity.class);
        doNothing().when(tableClient).upsertEntity(entityCaptor.capture());

        // Mock the findByFileId call to return the captured entity
        PagedIterable<TableEntity> mockIterable = mock(PagedIterable.class);
        when(mockIterable.stream()).thenAnswer(invocation -> Stream.of(entityCaptor.getValue()));
        when(tableClient.listEntities(any(ListEntitiesOptions.class), isNull(), isNull())).thenReturn(mockIterable);

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/secure-upload")
                        .file(mockFile)
                        .header("X-RapidAPI-User", "it-user")
                        .header("X-RapidAPI-Proxy-Secret", "it-secret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileId").exists())
                .andExpect(jsonPath("$.checksum").exists())
                .andExpect(jsonPath("$.downloadUrl").value("https://test.blob.core.windows.net/test-container/mock-file?sas-token"));

        // VERIFY
        verify(blobContainerClient, times(2)).getBlobClient(anyString());
        verify(tableClient, times(1)).upsertEntity(any());
    }

    @Test
    @DisplayName("POST /api/v1/secure-upload with 2MB file should return 200 OK")
    void given2MBFile_whenUploadFile_thenReturns200() throws Exception {
        // ARRANGE
        byte[] content = new byte[2 * 1024 * 1024]; // 2MB
        new Random().nextBytes(content);
        MockMultipartFile mockFile = new MockMultipartFile(
                "file",
                "large-file.bin",
                MediaType.APPLICATION_OCTET_STREAM_VALUE,
                content
        );

        // Capture the entity that is "saved"
        ArgumentCaptor<TableEntity> entityCaptor = ArgumentCaptor.forClass(TableEntity.class);
        doNothing().when(tableClient).upsertEntity(entityCaptor.capture());

        // Mock the findByFileId call to return the captured entity
        PagedIterable<TableEntity> mockIterable = mock(PagedIterable.class);
        when(mockIterable.stream()).thenAnswer(invocation -> Stream.of(entityCaptor.getValue()));
        when(tableClient.listEntities(any(ListEntitiesOptions.class), isNull(), isNull())).thenReturn(mockIterable);

        // ACT & ASSERT
        mockMvc.perform(multipart("/api/v1/secure-upload")
                        .file(mockFile)
                        .header("X-RapidAPI-User", "it-user")
                        .header("X-RapidAPI-Proxy-Secret", "it-secret"))
                .andExpect(status().isOk());
    }
}
