const { execSync } = require('child_process');
const fs = require('fs');

const dbs = [
  { service: 'course-service', db: 'lms_course_db' },
  { service: 'user-service', db: 'lms_user_db' },
  { service: 'order-service', db: 'lms_order_db' },
  { service: 'coupon-service', db: 'lms_coupon_db' },
  { service: 'review-service', db: 'lms_review_db' },
  { service: 'instructor-service', db: 'lms_instructor_db' },
  { service: 'notification-service', db: 'lms_notification_db' },
  { service: 'cart-service', db: 'lms_cart_db' },
  { service: 'wishlist-service', db: 'lms_wishlist_db' }
];

const results = {};

for (const item of dbs) {
  try {
    const tableCmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${item.db} -t -A -c "SELECT tablename FROM pg_tables WHERE schemaname='public' ORDER BY tablename;"`;
    const tables = execSync(tableCmd).toString().trim().split('\n').filter(Boolean);
    
    results[item.db] = { tables: {}, totalRows: 0 };
    for (const t of tables) {
      const colCmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${item.db} -t -A -c "SELECT column_name, data_type FROM information_schema.columns WHERE table_name='${t}' ORDER BY ordinal_position;"`;
      const cols = execSync(colCmd).toString().trim().split('\n').filter(Boolean);
      
      const countCmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${item.db} -t -A -c "SELECT count(*) FROM \\"${t}\\";"`;
      const count = parseInt(execSync(countCmd).toString().trim(), 10) || 0;
      
      results[item.db].tables[t] = {
        columns: cols.map(c => {
          const parts = c.split('|');
          return { name: parts[0], type: parts[1] };
        }),
        rowCount: count
      };
      results[item.db].totalRows += count;
    }
    console.log(`[${item.service}] ${item.db}: ${tables.length} tables, ${results[item.db].totalRows} total rows`);
  } catch (e) {
    console.error(`Error inspecting ${item.db}:`, e.message);
  }
}

fs.writeFileSync('scripts/pre_migration_db_snapshot.json', JSON.stringify(results, null, 2));
console.log('Saved baseline database snapshot to scripts/pre_migration_db_snapshot.json');

