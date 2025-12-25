package com.vaultedge.securefileapi.controller;

import com.azure.data.tables.TableClient;
import com.azure.storage.blob.BlobContainerClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
public class HealthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    // Mock Azure beans to prevent context startup failure
    @MockBean
    private BlobContainerClient blobContainerClient;

    @MockBean
    private TableClient tableClient;

    @Test
    @DisplayName("GET /health should be publicly accessible without RapidAPI secret")
    void givenNoSecret_whenGetHealth_thenReturns200() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
