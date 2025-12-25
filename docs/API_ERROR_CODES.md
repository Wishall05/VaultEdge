# API Error Code Catalog

This document lists the standardized error codes returned by the Secure File API.

## Format
All error responses follow this JSON structure:
```json
{
  "timestamp": "2023-10-27T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "errorCode": "VAL_001",
  "message": "Invalid file type.",
  "path": "/api/v1/secure-upload"
}
```

## Error Codes

### General Errors (GEN)
| Code | Description | HTTP Status | Troubleshooting |
| :--- | :--- | :--- | :--- |
| **GEN_001** | An unexpected system error occurred. | 500 | Retry the request. If the problem persists, contact support with the timestamp and correlation ID. |

### Authentication & Authorization (AUTH)
| Code | Description | HTTP Status | Troubleshooting |
| :--- | :--- | :--- | :--- |
| **AUTH_001** | Access Denied. | 403 | Ensure you are the owner of the file you are trying to access. Check your `X-RapidAPI-User` header. |
| **AUTH_002** | Missing or invalid authentication headers. | 403 | Verify that the `X-RapidAPI-Proxy-Secret` header is correctly configured in your RapidAPI dashboard. |

### File Operations (FILE)
| Code | Description | HTTP Status | Troubleshooting |
| :--- | :--- | :--- | :--- |
| **FILE_001** | File not found. | 404 | Check the `fileId` in your request URL. Ensure the file has not expired or been deleted. |
| **FILE_002** | File upload failed. | 500 | Retry the upload. Check your network connection. |

### Validation (VAL)
| Code | Description | HTTP Status | Troubleshooting |
| :--- | :--- | :--- | :--- |
| **VAL_001** | Invalid file type. | 400 | Ensure the file type is allowed (e.g., PDF, JPEG, PNG, JSON). Executables and scripts are blocked. |
| **VAL_002** | File size exceeds limit. | 400 | Ensure the file is smaller than 10MB. |
| **VAL_003** | Invalid request parameters. | 400 | Check your request parameters and body format. |
