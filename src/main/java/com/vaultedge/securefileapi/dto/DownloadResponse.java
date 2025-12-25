package com.vaultedge.securefileapi.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Data Transfer Object (DTO) representing the response for a download URL request.
 */
@Data
@RequiredArgsConstructor
public class DownloadResponse {

    private final String fileId;
    private final String downloadUrl;
    private final OffsetDateTime expiresAt;
}
