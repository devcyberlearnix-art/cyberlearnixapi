const fs = require('fs');
const path = require('path');
const dir = 'ai-service/build/test-results/test';
const files = fs.readdirSync(dir).filter(f => f.endsWith('.xml'));
let total = 0, failures = 0, skipped = 0;
console.log('AI-SERVICE TEST SUITE EXECUTION RESULTS:');
console.log('='.repeat(60));
files.forEach(f => {
  const content = fs.readFileSync(path.join(dir, f), 'utf8');
  const mTests = content.match(/tests="(\d+)"/);
  const mFailures = content.match(/failures="(\d+)"/);
  const mSkipped = content.match(/skipped="(\d+)"/);
  const mName = content.match(/name="([^"]+)"/);
  if (mTests) {
    const t = parseInt(mTests[1]);
    const fl = parseInt(mFailures ? mFailures[1] : 0);
    const sk = parseInt(mSkipped ? mSkipped[1] : 0);
    total += t; failures += fl; skipped += sk;
    const name = mName ? mName[1].split('.').pop() : f;
    console.log(name.padEnd(38) + ': ' + t + ' tests, ' + fl + ' failed, ' + sk + ' skipped');
  }
});
console.log('='.repeat(60));
console.log(`TOTAL AI-SERVICE TESTS: ${total} | PASSED: ${total - failures - skipped} | FAILED: ${failures} | SKIPPED: ${skipped}`);

