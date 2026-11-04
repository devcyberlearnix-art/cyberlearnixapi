# Asivo LMS — Complete Microservice API Forensic Audit & Insomnia Documentation

Welcome to the central documentation hub for the **Asivo LMS API Audit and Insomnia Collection Update**.

This repository contains the complete forensic audit, route verification, request body validation, and live runtime execution results for all microservices in the Asivo LMS platform.

---

## Documentation Index

| File | Title | Description |
|---|---|---|
| [01_MICROSERVICE_INVENTORY.md](./01_MICROSERVICE_INVENTORY.md) | Microservice Inventory | Architecture, ports, databases, schemas, and service roles. |
| [02_COMPLETE_API_INVENTORY.md](./02_COMPLETE_API_INVENTORY.md) | Complete API Inventory | Exhaustive matrix of all 478 discovered controller endpoints. |
| [03_REQUEST_BODY_VALIDATION.md](./03_REQUEST_BODY_VALIDATION.md) | Request Body Validation | DTO fields, types, Jakarta Bean Validation annotations, and constraints. |
| [04_PATH_AND_QUERY_PARAMETERS.md](./04_PATH_AND_QUERY_PARAMETERS.md) | Path & Query Parameters | Path variables, query parameters, types, defaults, and examples. |
| [05_MULTIPART_FILE_UPLOAD_AUDIT.md](./05_MULTIPART_FILE_UPLOAD_AUDIT.md) | Multipart File Upload Audit | File upload endpoints, form-data fields, MIME types, and storage. |
| [06_AUTHENTICATION_AUTHORIZATION.md](./06_AUTHENTICATION_AUTHORIZATION.md) | Authentication & Authorization | Public vs Protected routes, JWT verification, and header propagation. |
| [07_GATEWAY_ROUTE_VERIFICATION.md](./07_GATEWAY_ROUTE_VERIFICATION.md) | Gateway Route Verification | Spring Cloud Gateway routes, predicates, and ordering precedence. |
| [08_RESPONSE_AND_ERROR_CONTRACTS.md](./08_RESPONSE_AND_ERROR_CONTRACTS.md) | Response & Error Contracts | Standard envelopes (`ApiResponse`), HTTP status codes, and error models. |
| [09_INSOMNIA_UPDATE_REPORT.md](./09_INSOMNIA_UPDATE_REPORT.md) | Insomnia Update Report | Audit of Insomnia workspace updates, variables, and numbered folders. |
| [10_API_TEST_EXECUTION_REPORT.md](./10_API_TEST_EXECUTION_REPORT.md) | API Test Execution Report | Live test execution results against running Docker containers. |
| [11_CROSS_SERVICE_WORKFLOW_TESTS.md](./11_CROSS_SERVICE_WORKFLOW_TESTS.md) | Cross-Service Workflows | Full multi-service transactional integration test sequences. |
| [12_FINAL_API_READINESS_REPORT.md](./12_FINAL_API_READINESS_REPORT.md) | Final Readiness Report | Executive summary, metrics, and production sign-off. |

---

## Insomnia Collection Export Files

- **Root Collection Export:** [`lms-insomnia-collection.json`](../../lms-insomnia-collection.json)
- **Docs Export Copy:** [`docs/api-audit/lms-insomnia-collection.json`](./lms-insomnia-collection.json)
