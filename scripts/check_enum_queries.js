const fs = require('fs');
const path = require('path');
const dir = 'course-service/src/main/java/com/lms/courseservice/repository';
for (const f of fs.readdirSync(dir)) {
  if (f.endsWith('.java')) {
    const c = fs.readFileSync(path.join(dir, f), 'utf-8');
    const lines = c.split('\n');
    lines.forEach((l, idx) => {
      if (l.includes('@Query') || (l.includes("= '") && !l.includes('nativeQuery'))) {
        console.log(`${f}:${idx+1} -> ${l.trim()}`);
      }
    });
  }
}

