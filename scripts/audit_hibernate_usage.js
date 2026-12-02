const fs = require('fs');
const path = require('path');

const services = [
  'course-service', 'user-service', 'order-service', 'coupon-service',
  'review-service', 'instructor-service', 'notification-service',
  'cart-service', 'wishlist-service'
];

const auditResults = {};

for (const svc of services) {
  auditResults[svc] = {
    hibernateImports: [],
    hibernateProperties: [],
    entities: [],
    uuidFields: [],
    customQueries: [],
    converters: []
  };

  // 1. Scan Java files
  const javaDir = path.join(svc, 'src', 'main', 'java');
  function scanDir(dir) {
    if (!fs.existsSync(dir)) return;
    for (const f of fs.readdirSync(dir)) {
      const full = path.join(dir, f);
      if (fs.statSync(full).isDirectory()) {
        scanDir(full);
      } else if (f.endsWith('.java')) {
        const content = fs.readFileSync(full, 'utf-8');
        const lines = content.split('\n');
        
        // Check hibernate imports
        lines.forEach((l, idx) => {
          if (l.includes('org.hibernate')) {
            auditResults[svc].hibernateImports.push({ file: f, line: idx + 1, text: l.trim() });
          }
          if (l.includes('@Converter')) {
            auditResults[svc].converters.push({ file: f, line: idx + 1, text: l.trim() });
          }
          if (l.includes('UUID') && (content.includes('@Entity') || content.includes('@Embeddable'))) {
            if (l.includes('private UUID') || l.includes('protected UUID')) {
              auditResults[svc].uuidFields.push({ file: f, line: idx + 1, text: l.trim() });
            }
          }
          if (l.includes('@Query(')) {
            auditResults[svc].customQueries.push({ file: f, line: idx + 1, text: l.trim() });
          }
        });

        if (content.includes('@Entity')) {
          auditResults[svc].entities.push(f);
        }
      }
    }
  }
  scanDir(javaDir);

  // 2. Scan resources (application.yml, application.properties)
  const resDir = path.join(svc, 'src', 'main', 'resources');
  if (fs.existsSync(resDir)) {
    for (const f of fs.readdirSync(resDir)) {
      if (f.startsWith('application.') && (f.endsWith('.yml') || f.endsWith('.properties'))) {
        const content = fs.readFileSync(path.join(resDir, f), 'utf-8');
        content.split('\n').forEach((l, idx) => {
          if (l.toLowerCase().includes('hibernate')) {
            auditResults[svc].hibernateProperties.push({ file: f, line: idx + 1, text: l.trim() });
          }
        });
      }
    }
  }
}

fs.writeFileSync('scripts/hibernate_audit_report.json', JSON.stringify(auditResults, null, 2));
console.log('Hibernate audit completed and saved to scripts/hibernate_audit_report.json');

for (const svc of services) {
  console.log(`\n=== ${svc} ===`);
  console.log(`Hibernate Imports: ${auditResults[svc].hibernateImports.length}`);
  if (auditResults[svc].hibernateImports.length > 0) {
    auditResults[svc].hibernateImports.forEach(h => console.log(`  - [${h.file}:${h.line}] ${h.text}`));
  }
  console.log(`Hibernate Properties: ${auditResults[svc].hibernateProperties.length}`);
  if (auditResults[svc].hibernateProperties.length > 0) {
    auditResults[svc].hibernateProperties.forEach(p => console.log(`  - [${p.file}:${p.line}] ${p.text}`));
  }
  console.log(`Entities: ${auditResults[svc].entities.length}`);
  console.log(`UUID fields in entities: ${auditResults[svc].uuidFields.length}`);
  console.log(`Custom @Query instances: ${auditResults[svc].customQueries.length}`);
}

