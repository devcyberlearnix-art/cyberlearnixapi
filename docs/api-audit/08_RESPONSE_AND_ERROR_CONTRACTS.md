# 08 — Response & Error Contract Specifications

**Format:** Uniform JSON  
**Character Encoding:** UTF-8  

---

## 1. Standard Success Response Envelope (`ApiResponse<T>`)

Successful responses are wrapped in a predictable top-level structure:
```json
{
  "success": true,
  "message": "Operation completed successfully.",
  "data": { ... },
  "timestamp": "2026-11-05T00:03:59.744780663Z"
}
```

---

## 2. Standard Error Response Envelope

All uncaught exceptions and business logic errors intercepted by `GlobalExceptionHandler` produce the following contract:
```json
{
  "timestamp": "2026-11-04T18:35:22.410854410Z",
  "status": 404,
  "code": "RESOURCE_NOT_FOUND",
  "message": "Course not found with id: 1",
  "path": "/api/v1/cart",
  "traceId": "28ad8882-a904-4b68-b70c-1e9647f3ea61",
  "fieldErrors": null
}
```

---

## 3. HTTP Status Codes Matrix

| HTTP Status Code | Meaning | Standard Usage in Asivo LMS |
|---|---|---|
| `200 OK` | Success | Successful GET, PUT, PATCH, and operational queries |
| `201 CREATED` | Resource Created | Successful POST registration, course creation, order placement |
| `204 NO CONTENT` | Empty Success | Successful DELETE or event impression tracking |
| `400 BAD REQUEST` | Validation / Input Error | Missing required fields, invalid format, malformed JSON |
| `401 UNAUTHORIZED` | Authentication Required | Missing, expired, forged, or blacklisted JWT token |
| `403 FORBIDDEN` | Authorization Denied | Caller authenticated but lacks required role (`MAIN_ADMIN`, `INSTRUCTOR`) |
| `404 NOT FOUND` | Resource Missing | Non-existent entity ID in database |
| `409 CONFLICT` | State Conflict | Duplicate email registration or course already in cart/enrolled |
| `500 INTERNAL SERVER ERROR` | Server Exception | Uncaught runtime error |
| `502 BAD GATEWAY` | Downstream Unavailable | Downstream microservice offline or starting up |
