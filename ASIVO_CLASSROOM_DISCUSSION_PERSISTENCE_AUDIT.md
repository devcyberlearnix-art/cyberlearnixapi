# ASIVO LMS — CLASSROOM DISCUSSION PERSISTENCE AUDIT & SCHEMA DESIGN
## Forensic Analysis of Lecture Discussion Storage & Proposed Enterprise Architecture
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead  
**Component:** `FD_LMS/UI/src/components/classroom/LiveDiscussionHub.jsx`

---

### 1. Forensic Audit of Current Implementation

In `FD_LMS/UI/src/components/classroom/LiveDiscussionHub.jsx`, discussion persistence was investigated:

```javascript
// LiveDiscussionHub.jsx - Line 308-336
try {
  const res = await reviewApi.getCourseReviews(courseId || '1');
  const rawList = Array.isArray(res?.data) ? res.data : ...
} catch (err) {
  console.warn('[LiveDiscussionHub] reviewApi.getCourseReviews fallback to cache');
}

// Check local storage sync cache first
const cached = localStorage.getItem(`lms_classroom_chat_${courseId}`);
if (cached) {
  try {
    const parsed = JSON.parse(cached);
    ...
  }
}
```

#### Identified Defects:
1. **Domain Hijacking:** The component attempts to use `reviewApi.getCourseReviews()` and `reviewApi.addReview()` as a proxy for lecture discussions. Course reviews represent 1-per-student-per-course ratings with stars (1-5), verified enrollment checks, and moderation flags. They are structurally incompatible with conversational message threads, questions, and replies.
2. **Client-Side Fake Persistence:** When comments are submitted, the component writes to:
   `localStorage.setItem(`lms_classroom_chat_${courseId}`, JSON.stringify(messages));`
   - Messages are invisible to all other students in the course.
   - The instructor cannot view or answer questions.
   - Clearing browser history or opening the classroom on a phone wipes the conversation.
3. **No Real-Time Synchronization:** There is no WebSocket or STOMP broker channel propagating comments to other active students in the lecture.

---

### 2. Proposed PostgreSQL Schema Design

Target Database: `lms_course_db` (or dedicated discussion schema in `lms_review_db`).

```sql
-- 1. Lecture Discussion Threads Table
CREATE TABLE lecture_discussions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id BIGINT NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    section_id BIGINT REFERENCES sections(id) ON DELETE CASCADE,
    lecture_id BIGINT REFERENCES lectures(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    user_name VARCHAR(150) NOT NULL,
    user_avatar VARCHAR(500),
    user_role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    title VARCHAR(255),
    content TEXT NOT NULL,
    is_pinned BOOLEAN NOT NULL DEFAULT FALSE,
    is_resolved BOOLEAN NOT NULL DEFAULT FALSE,
    upvotes_count INT NOT NULL DEFAULT 0,
    replies_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_discussions_lecture ON lecture_discussions(lecture_id, created_at DESC);
CREATE INDEX idx_discussions_course ON lecture_discussions(course_id, created_at DESC);

-- 2. Discussion Replies Table
CREATE TABLE discussion_replies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    discussion_id UUID NOT NULL REFERENCES lecture_discussions(id) ON DELETE CASCADE,
    user_id UUID NOT NULL,
    user_name VARCHAR(150) NOT NULL,
    user_avatar VARCHAR(500),
    user_role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    content TEXT NOT NULL,
    is_instructor_answer BOOLEAN NOT NULL DEFAULT FALSE,
    upvotes_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_replies_discussion ON discussion_replies(discussion_id, created_at ASC);

-- 3. Discussion Upvotes Table (Prevents double upvoting)
CREATE TABLE discussion_upvotes (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    target_type VARCHAR(20) NOT NULL CHECK (target_type IN ('THREAD', 'REPLY')),
    target_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_upvote UNIQUE (user_id, target_type, target_id)
);
```

---

### 3. API Specification

- `GET /api/v1/courses/{courseId}/lectures/{lectureId}/discussions` (Paginated thread list).
- `POST /api/v1/courses/{courseId}/lectures/{lectureId}/discussions` (Create question/thread).
- `GET /api/v1/discussions/{discussionId}/replies` (Get discussion thread replies).
- `POST /api/v1/discussions/{discussionId}/replies` (Post reply).
- `POST /api/v1/discussions/{discussionId}/upvote` (Toggle upvote).
- `PATCH /api/v1/discussions/{discussionId}/resolve` (Instructor or author marks as resolved).
- `PATCH /api/v1/discussions/{discussionId}/pin` (Instructor pins to top of lecture).
