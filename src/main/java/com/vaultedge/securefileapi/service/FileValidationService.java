package com.vaultedge.securefileapi.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Service for validating uploaded files.
 */
public interface FileValidationService {

    /**
     * Validates the file against security rules (MIME type, size).
     *
     * @param file The file to validate.
     * @throws IllegalArgumentException if the file violates any rule.
     */
    void validate(MultipartFile file);
}
