const fs = require('fs');
const path = require('path');

const dir = 'course-service/src/main/java/com/lms/courseservice/entity';
const files = fs.readdirSync(dir).filter(f => f.endsWith('.java'));

console.log(`Found ${files.length} entity files in course-service`);

for (const f of files) {
  const content = fs.readFileSync(path.join(dir, f), 'utf-8');
  const tableMatch = content.match(/@Table\s*\(\s*name\s*=\s*"([^"]+)"/);
  const tableName = tableMatch ? tableMatch[1] : '(NO @Table)';
  
  // Find fields
  const lines = content.split('\n');
  const fields = [];
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i].trim();
    if (line.startsWith('private ') && !line.includes('static') && !line.includes('(')) {
      const colMatch = lines.slice(Math.max(0, i-4), i).join(' ').match(/@Column\s*\([^)]*name\s*=\s*"([^"]+)"/);
      const joinMatch = lines.slice(Math.max(0, i-4), i).join(' ').match(/@JoinColumn\s*\([^)]*name\s*=\s*"([^"]+)"/);
      const transient = lines.slice(Math.max(0, i-4), i).join(' ').includes('@Transient');
      const m = line.match(/private\s+([\w<>[\],\s]+)\s+(\w+);/);
      if (m) {
        fields.push({
          type: m[1],
          name: m[2],
          column: colMatch ? colMatch[1] : (joinMatch ? joinMatch[1] : (transient ? '(transient)' : null))
        });
      }
    }
  }
  const unmapped = fields.filter(fld => !fld.column);
  console.log(`- ${f} [table: ${tableName}]: ${fields.length} fields, ${unmapped.length} without explicit column`);
  if (unmapped.length > 0) {
    console.log(`    Unmapped: ${unmapped.map(u => u.name).join(', ')}`);
  }
}

