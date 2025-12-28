# Implementation Plan - Phase 2

This document outlines the planned features and enhancements for Phase 2, to be worked on after the successful MVP launch of Phase 1. The focus of Phase 2 is to add unique, monetizable value to the core API.

## Epic 7: Advanced Security & Compliance

### Stories:
*   **7.1 Implement Virus Scanning on Upload:** Integrate a virus scanning engine (e.g., ClamAV) to scan files upon upload and flag malicious content. This is a major security feature for applications handling user-generated content.
*   **7.2 Implement PII-safe Log Redaction:** Refine logging to automatically detect and mask Personally Identifiable Information (PII) like names, emails, or user IDs found in log messages.

## Epic 8: File Transformations & Intelligence

### Stories:
*   **8.1 Implement Image Thumbnail Generation:** On image upload, automatically generate and store thumbnails in various configurable sizes (e.g., 128x128, 512x512).
*   **8.2 Implement PDF to Image Conversion:** Add an endpoint that takes a PDF fileId and returns an image (e.g., PNG) of a specified page.

## Epic 9: Operational Excellence

### Stories:
*   **9.1 Implement Structured JSON Logging to Console:** Configure Logback to output logs as structured JSON, which is essential for effective parsing in cloud-based log collection systems.
*   **9.2 Optimize Logging with Direct Log Analytics Integration:** Configure a direct Logback appender to send structured JSON logs to an Azure Log Analytics workspace for improved performance and advanced querying capabilities.
*   **9.3 Implement Automated Certificate Rotation:** Set up automated rotation for all SSL/TLS certificates.

## Epic 10: Temporary & Ephemeral Storage

### Stories:
*   **10.1 Implement Time-to-Live (TTL) on Files:** Add an optional `expiresIn` parameter to the upload API, allowing users to create files that are automatically deleted after a specified duration (e.g., 24 hours).
