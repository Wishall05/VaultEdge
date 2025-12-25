package com.vaultedge.securefileapi.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Catalog of all API error codes.
 * Format: [CATEGORY]_[NUMBER]
 * Categories:
 * - GEN: General/System errors
 * - AUTH: Authentication/Authorization errors
 * - FILE: File-related errors
 * - VAL: Validation errors
 */
@Getter
@RequiredArgsConstructor
public enum ApiErrorCode {

    // General Errors
    GEN_001("An unexpected error occurred."),

    // Authentication/Authorization Errors
    AUTH_001("Access denied. You do not have permission to access this resource."),
    AUTH_002("Missing or invalid authentication headers."),

    // File Errors
    FILE_001("File not found."),
    FILE_002("File upload failed."),

    // Validation Errors
    VAL_001("Invalid file type."),
    VAL_002("File size exceeds the maximum allowed limit."),
    VAL_003("Invalid request parameters.");

    private final String defaultMessage;
}
