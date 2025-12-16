# VaultEdge Phase 1: Design Document

This document outlines the technical design for Phase 1 of VaultEdge, a secure file upload and download API. The goal of Phase 1 is to deliver a Minimum Viable Product (MVP) that is monetizable and can be launched on RapidAPI. This document translates the requirements from the [Phase 1 PRD](PRD-Phase1.md) into a concrete technical design.

## 1. System Architecture

The system is designed as a stateless, horizontally scalable API built with Java (Spring Boot) and deployed on Microsoft Azure.

### 1.1. High-Level Diagram

```mermaid
graph TD
    subgraph "Internet (Untrusted)"
        Client[Client Application]
    end

    subgraph "RapidAPI Gateway (Semi-Trusted)"
        A[RapidAPI Gateway]
    end

    subgraph "Azure VNet (Trusted Zone)"
        B[VaultEdge API]
        C[Azure Blob Storage]
        D[Azure Table Storage]
    end

    Client -- "1. Upload Request (File + User API Key)" --> A
    A -- "2. Forwarded Request (File + UserID Header)" --> B
    B -- "3. Store File" --> C
    B -- "4. Store Metadata" --> D
    B -- "5. Generate SAS URL" --> C
    B -- "6. Return fileId + SAS URL" --> A
    A -- "7. Forward Response" --> Client
    Client -- "8. Download via SAS URL" --> C
```

### 1.2. Components

*   **Client:** Any application (web, mobile, no-code) that needs to upload files.
*   **RapidAPI:** Acts as the API gateway, handling authentication, rate limiting, and billing. It passes a unique user identifier to the backend.
*   **VaultEdge API:** The core of the system, a Spring Boot application deployed as an Azure App Service. It handles file uploads, metadata storage, and download URL generation.
*   **Azure Blob Storage:** The primary storage for the uploaded files. Files are encrypted at rest.
*   **Azure Table Storage:** A low-cost NoSQL database used to store file metadata.

## 2. Detailed Component Design
   (The rest of the document remains as is, providing detailed design for endpoints, security, scalability, etc.)
   ...
