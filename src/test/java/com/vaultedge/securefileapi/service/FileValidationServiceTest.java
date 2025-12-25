package com.vaultedge.securefileapi.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileValidationServiceTest {

    private FileValidationServiceImpl validationService;

    @BeforeEach
    void setUp() {
        validationService = new FileValidationServiceImpl();
        
        // Configure allowed types
        ReflectionTestUtils.setField(validationService, "allowedContentTypes", List.of(
                "image/*",
                "text/*",
                "application/pdf",
                "application/json",
                "application/xml",
                "application/zip",
                "application/gzip",
                "application/x-tar",
                "application/octet-stream"
        ));

        // Configure blocked types
        ReflectionTestUtils.setField(validationService, "blockedContentTypes", List.of(
                "application/x-msdownload",
                "application/x-executable",
                "application/x-sh",
                "application/x-bat",
                "application/x-powershell",
                "application/x-msi",
                "application/java-archive",
                "application/javascript",
                "application/x-javascript"
        ));

        // Configure max file size (10 MB)
        ReflectionTestUtils.setField(validationService, "maxFileSize", 10 * 1024 * 1024L);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // image/*
            "image/png", "image/jpeg", "image/gif", "image/webp",
            // text/*
            "text/plain", "text/csv", "text/html",
            // Explicitly allowed
            "application/pdf",
            "application/json",
            "application/xml",
            "application/zip",
            "application/gzip",
            "application/x-tar",
            "application/octet-stream"
    })
    @DisplayName("Should accept all allowed content types")
    void givenValidContentType_whenValidate_thenDoesNotThrow(String contentType) {
        MultipartFile file = new MockMultipartFile("file", "test.file", contentType, "content".getBytes());
        assertDoesNotThrow(() -> validationService.validate(file));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "application/x-msdownload",
            "application/x-executable",
            "application/x-sh",
            "application/x-bat",
            "application/x-powershell",
            "application/x-msi",
            "application/java-archive",
            "application/javascript",
            "application/x-javascript"
    })
    @DisplayName("Should reject all blocked content types")
    void givenBlockedContentType_whenValidate_thenThrowsException(String contentType) {
        MultipartFile file = new MockMultipartFile("file", "test.file", contentType, "content".getBytes());
        assertThrows(IllegalArgumentException.class, () -> validationService.validate(file));
    }

    @Test
    @DisplayName("Should reject file exceeding max size")
    void givenFileTooLarge_whenValidate_thenThrowsException() {
        // Create a mock file that reports a size larger than 10MB
        MultipartFile file = new MockMultipartFile("file", "large.file", "application/pdf", new byte[0]) {
            @Override
            public long getSize() {
                return 10 * 1024 * 1024L + 1;
            }
        };
        
        assertThrows(IllegalArgumentException.class, () -> validationService.validate(file));
    }

    @Test
    @DisplayName("Should reject unknown content type not in allowed list")
    void givenUnknownContentType_whenValidate_thenThrowsException() {
        MultipartFile file = new MockMultipartFile("file", "test.xyz", "application/unknown", "content".getBytes());
        assertThrows(IllegalArgumentException.class, () -> validationService.validate(file));
    }
}
