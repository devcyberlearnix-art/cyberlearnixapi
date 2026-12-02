# ASIVO LMS — SECTION DESCRIPTION PERSISTENCE FIX REPORT
## Resolving Jackson Deserialization Mismatch & Database Schema Expansion
**Service:** `course-service` (Port 8083) | **Database:** `lms_course_db` | **Table:** `sections`

---

### 1. Root Cause Analysis

When an instructor created a curriculum section in the UI (`CreateCourse.jsx` or `SectionManager.jsx`), the request payload included a `description` field:
```json
{
  "title": "Module 1: Byzantine Fault Tolerance",
  "orderIndex": 1,
  "description": "Mathematical proof and network simulation of Paxos and Raft."
}
```

However, `course-service` rejected this request with HTTP `400 BAD_REQUEST` (`code: MALFORMED_REQUEST`).
- **Database Defect:** The PostgreSQL table `sections` lacked a `description` column.
- **Backend Entity Defect:** The Java entity `com.lms.courseservice.entity.Section` did not have a `description` property.
- **Jackson Strictness:** Because `DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES` was enabled in Spring Boot, the presence of the unexpected `description` key in the JSON payload caused Jackson to throw `UnrecognizedPropertyException`, aborting section creation.

---

### 2. Remediation Executed

1. **Database Migration:**
   Executed DDL on `lms_course_db`:
   ```sql
   ALTER TABLE sections ADD COLUMN IF NOT EXISTS description TEXT;
   ```

2. **Entity Enhancement (`Section.java`):**
   - Added `@JsonIgnoreProperties(ignoreUnknown = true)` to provide forward-compatibility.
   - Added column mapping:
     ```java
     @Column(columnDefinition = "TEXT")
     private String description;
     ```

3. **Compilation & Container Redeployment:**
   - Compiled with Gradle: `./gradlew.bat :course-service:bootJar` (BUILD SUCCESSFUL).
   - Rebuilt Docker image: `docker compose -f docker/compose.yml build course-service`.
   - Recreated container: `cyberlearnix-course-service`.

---

### 3. Verification & Database Proof

1. **API Call Evidence:**
   `POST /api/v1/courses/324/sections`
   ```json
   {
     "title": "Section 1 - Architecture Foundations",
     "orderIndex": 1,
     "description": "Deep dive into distributed systems persistence, WAL, and MVCC."
   }
   ```
   - HTTP Status: `200 OK`
   - Section ID: `2779`

2. **Direct PostgreSQL Verification:**
   ```sql
   SELECT id, course_id, title, description, order_index FROM sections WHERE id=2779;
   ```
   **Output:**
   ```text
     id  | course_id |                title                 |                          description                           | order_index 
   ------+-----------+--------------------------------------+----------------------------------------------------------------+-------------
    2779 |       324 | Section 1 - Architecture Foundations | Deep dive into distributed systems persistence, WAL, and MVCC. |           1
   ```

3. **GET DTO Verification:**
   `GET /api/v1/courses/324/sections` returns the persisted `description` field accurately in the response array.
