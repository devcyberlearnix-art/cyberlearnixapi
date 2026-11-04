# 03 — Response Contracts, Envelopes & Error Models

**Character Set:** UTF-8  
**Content-Type:** `application/json`  

---

## 1. Standard Success Envelope (`ApiResponse<T>`)

Across all services, successful responses are packaged in a standardized envelope:
```json
{
  "success": true,
  "message": "Operation completed successfully.",
  "data": { ... },
  "timestamp": "2026-11-05T00:03:59.744780663Z"
}
```

---

## 2. Standard Error Envelope

When an error or validation failure occurs:
```json
{
  "timestamp": "2026-11-04T18:35:22.410854410Z",
  "status": 404,
  "code": "RESOURCE_NOT_FOUND",
  "message": "Course not found with id: 400",
  "path": "/api/v1/cart",
  "traceId": "28ad8882-a904-4b68-b70c-1e9647f3ea61",
  "fieldErrors": null
}
```

When field validation fails (`400 BAD REQUEST`):
```json
{
  "timestamp": "2026-11-04T18:35:05.766686890Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Instructor ID is required",
  "path": "/api/v1/cart",
  "traceId": "a113a809-2e46-4920-977f-af1355b8ca53",
  "fieldErrors": {
    "instructorId": "Instructor ID is required"
  }
}
```

---

## 3. Expected HTTP Status Codes

| Status Code | Meaning | Standard Scenario in Asivo LMS |
|---|---|---|
| `200 OK` | Success | Successful GET query, profile update, search |
| `201 CREATED` | Created | Successful registration, course creation, order placement |
| `204 NO CONTENT` | Empty Success | Successful deletion, impression logging |
| `400 BAD REQUEST` | Validation Error | Constraint violation, missing required parameter |
| `401 UNAUTHORIZED` | Auth Required | Missing, forged, or blacklisted token |
| `403 FORBIDDEN` | Access Denied | Authenticated user lacks required role |
| `404 NOT FOUND` | Not Found | Non-existent entity ID in PostgreSQL |
| `409 CONFLICT` | Conflict | Duplicate email or course already in cart |
| `500 SERVER ERROR` | Internal Failure | Unhandled runtime exception |
