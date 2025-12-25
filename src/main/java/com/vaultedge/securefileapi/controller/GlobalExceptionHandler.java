package com.vaultedge.securefileapi.controller;

import com.vaultedge.securefileapi.dto.ApiErrorCode;
import com.vaultedge.securefileapi.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.io.FileNotFoundException;
import java.nio.file.AccessDeniedException;
import java.time.OffsetDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFileNotFoundException(FileNotFoundException ex, WebRequest request) {
        return buildResponse(ex, HttpStatus.NOT_FOUND, ApiErrorCode.FILE_001, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        return buildResponse(ex, HttpStatus.FORBIDDEN, ApiErrorCode.AUTH_001, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, WebRequest request) {
        // Determine if it's a validation error or a generic bad request
        // For now, we map all IllegalArgumentExceptions to VAL_001 (Invalid File Type) or VAL_003 (Invalid Request)
        // Ideally, we would have specific exception subclasses.
        return buildResponse(ex, HttpStatus.BAD_REQUEST, ApiErrorCode.VAL_001, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        LOGGER.error("An unexpected error occurred", ex);
        return buildResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, ApiErrorCode.GEN_001, request);
    }

    private ResponseEntity<ErrorResponse> buildResponse(Exception ex, HttpStatus status, ApiErrorCode errorCode, WebRequest request) {
        // Use the exception message if available, otherwise use the default message from the error code
        String message = (ex.getMessage() != null && !ex.getMessage().isEmpty()) ? ex.getMessage() : errorCode.getDefaultMessage();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(OffsetDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .errorCode(errorCode.name())
                .message(message)
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return new ResponseEntity<>(errorResponse, status);
    }
}
