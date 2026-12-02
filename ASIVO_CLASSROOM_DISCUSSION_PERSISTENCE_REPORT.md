# ASIVO LMS — CLASSROOM DISCUSSION PERSISTENCE REPORT
## Architectural Blueprint for High-Concurrency Discussion Persistence
**Target Service:** `course-service` (Port 8083) | **Database:** `lms_course_db` | **Component:** `LiveDiscussionHub.jsx`

---

### 1. Current State & Limitations

In `FD_LMS/UI/src/components/classroom/LiveDiscussionHub.jsx`, student messages within the active course workspace are synchronized to:
```javascript
localStorage.setItem(`lms_classroom_chat_${courseId}`, JSON.stringify(messages));
```
This pattern has significant drawbacks:
- Messages are isolated to a single browser. Other enrolled students and course instructors cannot view incoming inquiries.
- Clearing browser cache or switching devices wipes classroom conversation history.
- Code snippets and architectural solutions shared by instructors are lost.

---

### 2. Proposed Architectural Model

To elevate classroom discussions to enterprise durability, the following database-backed persistence model is designed for `course-service`:

#### A. PostgreSQL Schema (`lms_course_db`)
```sql
CREATE TABLE IF NOT EXISTS classroom_discussions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    lecture_id BIGINT REFERENCES lectures(id) ON DELETE SET NULL,
    user_id UUID NOT NULL,
    user_name VARCHAR(150) NOT NULL,
    user_role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    avatar_url VARCHAR(500),
    content TEXT NOT NULL,
    code_snippet TEXT,
    code_language VARCHAR(50),
    upvotes_count INT NOT NULL DEFAULT 0,
    is_solved BOOLEAN NOT NULL DEFAULT FALSE,
    parent_id UUID REFERENCES classroom_discussions(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_discussions_course_lecture ON classroom_discussions(course_id, lecture_id);
CREATE INDEX idx_discussions_parent ON classroom_discussions(parent_id);
```

#### B. REST API Endpoints
- `GET /api/v1/courses/{courseId}/discussions?lectureId={lectureId}&page=0&size=50`
- `POST /api/v1/courses/{courseId}/discussions` (Requires Student or Instructor JWT)
- `POST /api/v1/courses/{courseId}/discussions/{discussionId}/upvote`
- `PUT /api/v1/courses/{courseId}/discussions/{discussionId}/solve` (Instructor / Author only)

#### C. Real-Time Streaming Path
For active live discussions during interactive labs, Spring WebSocket (`STOMP`) or Server-Sent Events (SSE) should broadcast new `classroom_discussions` rows to `/topic/course/{courseId}/discussions`, backed by Redis pub/sub.
