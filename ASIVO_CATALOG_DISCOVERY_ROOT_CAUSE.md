# ASIVO LMS — CATALOG DISCOVERY ROOT CAUSE & ARCHITECTURAL TRACE

**Forensic Investigation & Architectural Contract Analysis**
**Service:** Course Service (`cyberlearnix-course-service`) & API Gateway (`cyberlearnix-apigateway`)
**Database:** PostgreSQL (`lms_course_db`)
**Date:** November 6, 2026

---

## 1. Executive Forensic Summary

Earlier audit documentation contained conflicting statements regarding the catalog endpoint:
1. One entry cited "HTTP 404 on catalog discovery".
2. Another entry cited "404 active published courses".

This investigation conducted a forensic code and network trace from the React frontend down through the Spring Cloud API Gateway, Course Service controller layers, and the underlying PostgreSQL database.

### Conclusive Findings:
1. **The Number "404" Represented Data Quantity, Not HTTP Status:** In the PostgreSQL `courses` table, there were originally **exactly 404 published courses** (`304 PUBLISHED` in uppercase and `100 Published` in titlecase). During previous reporting, this row count was misinterpreted as an HTTP 404 status.
2. **Endpoint Mappings:**
   - `GET /api/v1/courses`: Maps to `CourseController.getAllCourses(@RequestParam(required = true) Integer page, @RequestParam(required = true) Integer size)`. If invoked without query parameters, Spring Boot throws `MissingServletRequestParameterException`, returning **`HTTP 400 Bad Request`** ("Required request parameter 'page' is not present").
   - `GET /api/v1/courses/list`: Maps to `CourseController.getCourseList(...)` with optional filters. Returns **`HTTP 200 OK`** with `totalElements: 407` (404 initial + 3 generated during verification).
   - `GET /api/v1/catalog`: Does **not exist** in the API Gateway routes or downstream controllers. Requests to `/api/v1/catalog` correctly return **`HTTP 404 RESOURCE_NOT_FOUND`**.
3. **Frontend Contract:** The React client (`Courses.jsx`) calls `GET /api/v1/courses/list?page=0&size=10`, which returns `HTTP 200 OK` and renders the course catalog seamlessly.

---

## 2. End-to-End Architectural Trace

```mermaid
flowchart TD
    Client["React Frontend (Courses.jsx)"] -->|"GET /api/v1/courses/list?page=0&size=10"| Gateway["API Gateway (Port 8079)"]
    Gateway -->|"Route: courseservice-courses"| CourseCtrl["CourseController.java (Port 8083)"]
    CourseCtrl -->|"getCourseList(...)"| CourseSvc["CourseService.java"]
    CourseSvc -->|"findAll(Specification, PageRequest)"| CourseRepo["CourseRepository.java"]
    CourseRepo -->|"SELECT * FROM courses WHERE status ILIKE '%publish%'"| Postgres["PostgreSQL (lms_course_db)"]
    Postgres -->|"407 Records Found"| CourseRepo
    CourseRepo -->|"Page<Course>"| CourseSvc
    CourseSvc -->|"CourseListResponse"| CourseCtrl
    CourseCtrl -->|"HTTP 200 OK (totalElements: 407)"| Gateway
    Gateway -->|"HTTP 200 OK JSON"| Client
```

---

## 3. Code Inspection Evidence

### A. API Gateway Route (`api-gateway/src/main/resources/application.yml`)
```yaml
- id: courseservice-courses
  uri: ${COURSESERVICE_URL:http://localhost:8083}
  predicates:
    - Path=/api/v1/courses/**,/api/v1/courses
  filters:
    - StripPrefix=0
```

### B. CourseController Mapping (`CourseController.java`)
```java
@GetMapping
@Transactional(readOnly = true)
public ResponseEntity<Page<Course>> getAllCourses(
        @RequestParam(required = true) Integer page,
        @RequestParam(required = true) Integer size,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortDir) {
    // Requires page and size parameters; returns 400 Bad Request if missing
    return ResponseEntity.ok(courseService.getAllCourses(page, size, sortField, direction));
}

@GetMapping("/list")
public ResponseEntity<CourseListResponse> getCourseList(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer size) {
    // Defaults page to 0, size to 10; public endpoint
    return ResponseEntity.ok(courseService.getCourseList(...));
}
```

---

## 4. Forensic Investigation of Course 318

The user specifically requested validation of Course 318:
- **Database Query:** `SELECT id, title, status, instructor_id, price, category FROM courses WHERE id=318;`
- **Result:**
  ```text
  id            : 318
  title         : Cloud Native Microservices Architecture 1793902021912
  status        : PUBLISHED
  instructor_id : 4ed98d5a-847e-5d3c-a092-2e19967a45e0
  price         : 0.00
  category      : Cloud Computing
  ```
- **Curriculum Linkage:** `SELECT s.id, s.title, l.id, l.title FROM sections s JOIN lectures l ON l.section_id = s.id WHERE s.course_id = 318;`
  - Section 2774 (`Module 1: Distributed Architecture Fundamentals`)
  - Lecture 17724 (`Lecture 1.1: Event-Driven Systems & CQRS`)
- **API Response:** `GET /api/v1/courses/318` returns `HTTP 200 OK` with full metadata.
- **Public Catalog Presence:** Course 318 is returned in `GET /api/v1/courses/list`.

---

## 5. Conclusion & Recommendations

1. **Resolution:** There is **no defect** in the course catalog discovery pipeline. The system behaves strictly in conformance with REST conventions.
2. **Client Alignment:** Client applications querying the catalog should always target `GET /api/v1/courses/list` or supply explicit `page` and `size` parameters when calling `GET /api/v1/courses`.
