package com.vaultedge.securefileapi.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Data Transfer Object (DTO) representing the successful response for a file upload.
 * This class defines the public API contract for the upload endpoint.
 */
@Data
@RequiredArgsConstructor
public class UploadResponse {

    private final String fileId;
    private final String downloadUrl;
    private final String checksum;
    private final OffsetDateTime expiresAt;

}
