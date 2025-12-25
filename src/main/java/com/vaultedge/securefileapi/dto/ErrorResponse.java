package com.vaultedge.securefileapi.dto;

import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Standard error response structure for the API.
 */
@Data
@Builder
public class ErrorResponse {
    private OffsetDateTime timestamp;
    private int status;
    private String error;
    private String errorCode; // e.g., "FILE_001"
    private String message;
    private String path;
}
