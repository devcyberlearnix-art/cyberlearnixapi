const fs = require('fs');
const path = require('path');

// 1. Clean Courses.jsx
const coursesPath = path.resolve('../FD_LMS/UI/src/pages/admin/Courses.jsx');
if (fs.existsSync(coursesPath)) {
  let content = fs.readFileSync(coursesPath, 'utf8').replace(/\r\n/g, '\n');

  // Replace fetchCourses map with direct apiCourses mapping
  content = content.replace(
    /const localCourses = JSON\.parse\(localStorage\.getItem\("lms_custom_courses"\) \|\| "\[\]"\);[\s\S]*?const allCourses = Array\.from\(map\.values\(\)\);/,
    'const allCourses = apiCourses;'
  );

  // Replace handleAdminCreateCourse mock fallback
  content = content.replace(
    /try \{\s*await instructorApi\.createCourse\(user\?\.id \|\| "admin", payload\);\s*\} catch \(err\) \{\s*console\.warn\("\[Admin\] API createCourse mock fallback"\);\s*\}[\s\S]*?setCourses\(prev => \[payload, \.\.\.prev\]\);/,
    `// Authoritative PostgreSQL creation via backend API
      const backendPayload = {
        title: createForm.title.trim(),
        description: createForm.description.trim(),
        category: createForm.category,
        level: createForm.level,
        price: parseFloat(createForm.price) || 0,
        language: createForm.language,
        status: "PUBLISHED",
        instructorId: user?.id || "4ed98d5a-847e-5d3c-a092-2e19967a45e0"
      };
      await courseApi.createCourse(backendPayload);
      await fetchCourses();`
  );

  // Remove remaining localStorage calls for lms_custom_courses in patch, edit, status, delete
  content = content.replace(
    /\/\/ Update real-time local storage array `lms_custom_courses`[\s\S]*?localStorage\.setItem\("lms_custom_courses", JSON\.stringify\(updatedList\)\);/g,
    '// Updated in PostgreSQL'
  );
  content = content.replace(
    /const localCourses = JSON\.parse\(localStorage\.getItem\("lms_custom_courses"\) \|\| "\[\]"\);[\s\S]*?localStorage\.setItem\("lms_custom_courses", JSON\.stringify\(updatedList\)\);/g,
    '// Updated in PostgreSQL'
  );
  content = content.replace(
    /const localList = JSON\.parse\(localStorage\.getItem\("lms_custom_courses"\) \|\| "\[\]"\);[\s\S]*?localStorage\.setItem\("lms_custom_courses", JSON\.stringify\(filtered\)\);/g,
    '// Deleted in PostgreSQL'
  );

  fs.writeFileSync(coursesPath, content, 'utf8');
  console.log('✅ Cleaned admin/Courses.jsx');
}

// 2. Clean CreateCourse.jsx
const createCoursePath = path.resolve('../FD_LMS/UI/src/pages/instructor/CreateCourse.jsx');
if (fs.existsSync(createCoursePath)) {
  let content = fs.readFileSync(createCoursePath, 'utf8').replace(/\r\n/g, '\n');

  // Remove check local storage custom courses first
  content = content.replace(
    /\/\/ Check local storage custom courses first for instantaneous hydration[\s\S]*?if \(localCourse && isMounted\) \{[\s\S]*?return;\s*\}/,
    '// Fetch directly from authoritative PostgreSQL API'
  );

  fs.writeFileSync(createCoursePath, content, 'utf8');
  console.log('✅ Cleaned instructor/CreateCourse.jsx');
}

// 3. Clean CourseDetail.jsx
const courseDetailPath = path.resolve('../FD_LMS/UI/src/pages/instructor/CourseDetail.jsx');
if (fs.existsSync(courseDetailPath)) {
  let content = fs.readFileSync(courseDetailPath, 'utf8').replace(/\r\n/g, '\n');

  // Remove local custom courses cache check
  content = content.replace(
    /\/\/ 1\. Check real-time local custom courses cache first[\s\S]*?if \(localMatch\) \{[\s\S]*?return;\s*\}/,
    '// Fetch directly from authoritative PostgreSQL API'
  );

  // Remove localStorage on delete
  content = content.replace(
    /const localList = JSON\.parse\(localStorage\.getItem\("lms_custom_courses"\) \|\| "\[\]"\);[\s\S]*?localStorage\.setItem\("lms_custom_courses", JSON\.stringify\(filtered\)\);/g,
    '// Removed from PostgreSQL'
  );

  // Remove localStorage on status change
  content = content.replace(
    /const localList = JSON\.parse\(localStorage\.getItem\("lms_custom_courses"\) \|\| "\[\]"\);[\s\S]*?localStorage\.setItem\("lms_custom_courses", JSON\.stringify\(updatedList\)\);/g,
    '// Status updated in PostgreSQL'
  );

  fs.writeFileSync(courseDetailPath, content, 'utf8');
  console.log('✅ Cleaned instructor/CourseDetail.jsx');
}

