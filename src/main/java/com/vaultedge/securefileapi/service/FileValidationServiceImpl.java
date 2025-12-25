package com.vaultedge.securefileapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.PatternMatchUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class FileValidationServiceImpl implements FileValidationService {

    @Value("#{'${file.upload.allowed-content-types}'.split(',')}")
    private List<String> allowedContentTypes;

    @Value("#{'${file.upload.blocked-content-types}'.split(',')}")
    private List<String> blockedContentTypes;

    @Value("${file.upload.max-size-bytes:10485760}") // Default 10MB
    private long maxFileSize;

    @Override
    public void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty.");
        }

        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds the maximum allowed limit.");
        }

        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("File content type cannot be null.");
        }

        // 1. Check if explicitly blocked
        if (isMatch(contentType, blockedContentTypes)) {
            throw new IllegalArgumentException("File type is explicitly blocked: " + contentType);
        }

        // 2. Check if allowed
        if (!isMatch(contentType, allowedContentTypes)) {
            throw new IllegalArgumentException("File type not allowed: " + contentType);
        }
    }

    private boolean isMatch(String contentType, List<String> patterns) {
        for (String pattern : patterns) {
            if (PatternMatchUtils.simpleMatch(pattern, contentType)) {
                return true;
            }
        }
        return false;
    }
}
