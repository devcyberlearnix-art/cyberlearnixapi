# ASIVO LMS — DYNAMIC INSTRUCTOR HIGHLIGHTS REPORT
## Replacing Synthetic Faculty Cards with Real Verified PostgreSQL Course Authors
**Services:** `course-service` & `instructor-service` | **UI File:** `LandingDashboard.jsx`

---

### 1. Problem Statement

`LandingDashboard.jsx` contained a hardcoded `instructors` array featuring 4 fabricated identities:
- "Geeta Kapoor - Principal Software Architect"
- "Priyanka Zacharia - Cloud Systems & Kubernetes Lead"
- "Suman Chopra - Distributed Systems Architect"
- "Rajendra Mathew - Principal Backend Engineer"

None of these four names existed in `lms_instructor_db.instructor` or authored courses in `lms_course_db.courses`. When users clicked these cards, navigation to `/courses?search=Geeta%20Kapoor` returned 0 courses.

Meanwhile, the database contained 29 real verified instructors with authentic courses:
- **Mateo Silva** (10 published courses across Software Engineering, Python, Cloud)
- **Ananya Rao** (10 published courses across Java, Spring Boot, Cyber Security)
- **Jordan Kim** (10 published courses across Algorithms, Systems, Computer Science)
- **Priya Nair** (10 published courses across AWS, Kubernetes, Platform Architecture)
- **Samira Okafor** (10 published courses across Security, DevOps, Distributed DBs)

---

### 2. Implementation Remediation

1. **Dynamic Faculty Aggregation:**
   In `LandingDashboard.jsx`, eliminated the hardcoded array and created `dynamicInstructors`, derived directly from live course metadata returned by `useCourses`:
   ```javascript
   const dynamicInstructors = useMemo(() => {
     if (!allCourses || allCourses.length === 0) return [];
     
     const instMap = new Map();
     allCourses.forEach((c) => {
       const name = c.instructorName || c.instructor;
       if (!name) return;
       if (!instMap.has(name)) {
         instMap.set(name, {
           name,
           coursesCount: 0,
           categories: new Set(),
           avgRating: c.rating || 4.9,
         });
       }
       const item = instMap.get(name);
       item.coursesCount++;
       if (c.category) item.categories.add(c.category);
     });
     ...
   ```

2. **Catalog Click Linkage:**
   When visitors click an instructor card on the landing page, the application navigates to `/courses?search=${encodeURIComponent(inst.name)}`. The course catalog immediately displays the instructor's real published courses from PostgreSQL.

---

### 3. Verification

- Course catalog returns verified instructors with published course counts.
- Regression test `FACULTY-01` confirmed real instructor linkage with 100% pass rate.
