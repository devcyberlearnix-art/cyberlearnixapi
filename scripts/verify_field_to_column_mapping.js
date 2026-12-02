const fs = require('fs');
const path = require('path');
const snapshot = require('./pre_migration_db_snapshot.json');

const services = [
  { service: 'course-service', db: 'lms_course_db', dir: 'course-service/src/main/java/com/lms/courseservice/entity' },
  { service: 'user-service', db: 'lms_user_db', dir: 'user-service/src/main/java/com/user/register/entity' },
  { service: 'order-service', db: 'lms_order_db', dir: 'order-service/src/main/java/com/lms/orderservice/entity' },
  { service: 'coupon-service', db: 'lms_coupon_db', dir: 'coupon-service/src/main/java/com/lms/coupon_service/entity' },
  { service: 'review-service', db: 'lms_review_db', dir: 'review-service/src/main/java/com/lms/review/entity' },
  { service: 'instructor-service', db: 'lms_instructor_db', dir: 'instructor-service/src/main/java/com/example/instructorservice/entity' },
  { service: 'notification-service', db: 'lms_notification_db', dir: 'notification-service/src/main/java/com/example/notification/entity' },
  { service: 'cart-service', db: 'lms_cart_db', dir: 'cart-service/src/main/java/com/lms/cart_service/entity' },
  { service: 'wishlist-service', db: 'lms_wishlist_db', dir: 'wishlist-service/src/main/java/com/lms/wishlist_service/entity' }
];

function toSnakeCase(str) {
  return str.replace(/([a-z0-9])([A-Z])/g, '$1_$2').toLowerCase();
}

console.log('Verifying Entity Field <-> Database Column Mappings Across All 9 Services:\n');

for (const s of services) {
  if (!fs.existsSync(s.dir)) {
    console.log(`[ERROR] Directory not found: ${s.dir}`);
    continue;
  }
  const files = fs.readdirSync(s.dir).filter(f => f.endsWith('.java'));
  const dbTables = snapshot[s.db].tables;
  let matches = 0;
  let mismatches = 0;
  let missingExplicit = 0;

  for (const f of files) {
    const content = fs.readFileSync(path.join(s.dir, f), 'utf-8');
    if (!content.includes('@Entity')) continue;
    const tableMatch = content.match(/@Table\s*\(\s*name\s*=\s*"([^"]+)"/);
    const tableName = tableMatch ? tableMatch[1] : toSnakeCase(f.replace('.java', ''));
    const tableCols = dbTables[tableName] ? dbTables[tableName].columns.map(c => c.name) : [];

    if (!dbTables[tableName]) {
      console.log(`  [WARN] ${s.service} -> Entity ${f}: Table "${tableName}" not in DB ${s.db}!`);
      continue;
    }

    const lines = content.split('\n');
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i].trim();
      if (line.startsWith('private ') && !line.includes('static') && !line.includes('(')) {
        const colMatch = lines.slice(Math.max(0, i - 4), i).join(' ').match(/@Column\s*\([^)]*name\s*=\s*"([^"]+)"/);
        const joinMatch = lines.slice(Math.max(0, i - 4), i).join(' ').match(/@JoinColumn\s*\([^)]*name\s*=\s*"([^"]+)"/);
        const isElementCollection = lines.slice(Math.max(0, i - 4), i).join(' ').includes('@ElementCollection');
        const isTransient = lines.slice(Math.max(0, i - 4), i).join(' ').includes('@Transient');
        if (isTransient || isElementCollection) continue;

        const m = line.match(/private\s+([\w<>[\],\s]+)\s+(\w+);/);
        if (m) {
          const fieldName = m[2];
          const explicitCol = colMatch ? colMatch[1] : (joinMatch ? joinMatch[1] : null);
          const expectedSnake = toSnakeCase(fieldName);

          if (explicitCol) {
            if (tableCols.includes(explicitCol)) {
              matches++;
            } else {
              console.log(`  [MISMATCH] ${s.service} ${f}.${fieldName}: explicit "${explicitCol}" not in ${tableName}`);
              mismatches++;
            }
          } else {
            missingExplicit++;
            if (tableCols.includes(expectedSnake) || tableCols.includes(fieldName.toLowerCase())) {
              matches++;
            } else {
              console.log(`  [UNMAPPED MISMATCH] ${s.service} ${f}.${fieldName} (snake: ${expectedSnake}) not in ${tableName}`);
              mismatches++;
            }
          }
        }
      }
    }
  }
  console.log(`[${s.service}] Matches: ${matches}, Missing Explicit @Column: ${missingExplicit}, Mismatches: ${mismatches}`);
}
