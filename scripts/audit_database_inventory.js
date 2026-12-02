const { execSync } = require('child_process');

const dbs = [
  'lms_user_db',
  'lms_admin_db',
  'lms_course_db',
  'lms_cart_db',
  'lms_coupon_db',
  'lms_order_db',
  'lms_payment_db',
  'lms_review_db',
  'lms_instructor_db',
  'lms_wishlist_db',
  'lms_notification_db',
  'lms_file_db'
];

for (const db of dbs) {
  try {
    const cmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${db} -t -c "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE' ORDER BY table_name;"`;
    const out = execSync(cmd).toString();
    const tables = out.split('\n').map(t => t.trim()).filter(Boolean);
    console.log(`=== ${db} (${tables.length} tables) ===`);
    for (const t of tables) {
      try {
        const count = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${db} -t -c "SELECT count(*) FROM \\"${t}\\";"`).toString().trim();
        console.log(`  - ${t}: ${count} rows`);
      } catch (e) {
        console.log(`  - ${t}: error reading count`);
      }
    }
  } catch (err) {
    console.log(`Error querying ${db}: ${err.message}`);
  }
}

