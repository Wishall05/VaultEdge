# Implementation Plan - Phase 1 (MVP)

This document outlines the tasks required to launch the Minimum Viable Product (MVP) of the Secure File API.

## Epic 1: Foundational Setup & CI/CD
Description: Establish the core project skeleton, minimal Azure environment, and automated CI/CD pipeline.
Stories:
1.1 Initialize Spring Boot project with dependencies (Web, Azure Blob, Azure Tables).
1.2 Manually provision Azure App Service, Blob Storage, and Table Storage; document steps.
1.3 Create GitHub Actions pipeline (build → test → package).
1.4 Configure staging/prod profiles using Spring profiles.
1.5 Add internal docs: architecture diagram + developer setup guide.

## Epic 2: Core Upload API
Description: Implement secure upload, metadata persistence, validation, and reliability.
Stories:
2.1 Define FileMetadata model and Table Storage repository/service.
2.2 Implement POST /secure-upload.
2.3 Implement RapidAPI gateway secret validation interceptor.
2.4 Implement FileValidationService (size, MIME).
2.5 Implement StorageService (Blob upload + metadata save).
2.6 Add Blob retry policy (exponential backoff).
2.7 Add unit + integration tests.
2.8 Configure Spring multipart upload limits to avoid memory pressure.

## Epic 3: Core Download API
Description: Implement secure SAS-based download URL flow.
Stories:
3.1 Implement GET /files/{fileId}/download-url.
3.2 Owner authorization using metadata from Table Storage.
3.3 Implement SAS generator (short-lived URL).
3.4 Add unit + integration tests.

## Epic 4: Security Hardening & Observability
Description: Build required operational & security controls for a secure MVP launch.
Stories:
4.1 Implement global exception handler with consistent JSON schema.
4.2 Add API error code catalog & consistent error code returns.
4.3 Implement GET /health.
4.4 Add correlation ID generation & propagation (X-Request-ID).
4.5 Configure strict CORS policy.
4.6 Integrate Azure Key Vault for secrets. Move secrets (azure.storage.connection-string, rapidapi.proxy.secret) from properties files to Key Vault.
4.7 Enable Dependabot + GitHub secret scanning.

## Epic 5: Staging & Production Deployment
Description: Prepare the system for real-world operations and performance targets.
Stories:
5.0 Define Phase-1 NFRs (latency, throughput, storage growth).
5.1 Deploy to staging automatically via CI/CD.
5.2 Deploy to production via manual approval pipeline.
5.3 Configure Azure alerts (5xx errors, CPU, storage cost alerts).
5.4 Perform load testing (k6/JMeter) based on NFRs.
5.5 Add Comprehensive Integration Tests for Failure Scenarios (e.g., bad auth, invalid files).
5.6 Perform end-to-end tests in staging.
5.7 Implement File Extension Validation (Block dangerous extensions like .sh, .exe regardless of MIME type).

## Epic 6: Launch & Finalization
Stories:
6.1 Configure API + pricing on RapidAPI.
6.2 Publish public API documentation.
6.3 Final security/configuration review before production.
6.4 Create operational runbook (deploy, rollback, logs, alerts, troubleshooting).
