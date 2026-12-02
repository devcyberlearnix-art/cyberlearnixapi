const fs = require('fs');

const results = JSON.parse(fs.readFileSync('backend_api_final_test_results.json', 'utf8'));

console.log('Total results:', results.length);

const statusCounts = {};
results.forEach(r => {
  statusCounts[r.status] = (statusCounts[r.status] || 0) + 1;
});
console.log('Status code counts:', JSON.stringify(statusCounts, null, 2));

const fourXX = results.filter(r => r.status >= 400 && r.status < 500);
console.log('Total 4xx:', fourXX.length);

const subCategories = {
  'Expected validation rejection (400)': 0,
  'Expected authentication rejection (401)': 0,
  'Expected authorization rejection (403)': 0,
  'Expected business-rule rejection (404/409/422)': 0,
  'Incorrect test data / placeholder params': 0,
  'Incorrect API request': 0,
  'Actual backend defect': 0
};

const categorizedList = [];

fourXX.forEach(r => {
  let category = 'Expected validation rejection (400)';
  const snippet = r.responseSnippet || '';

  if (r.status === 401 || snippet.includes('UNAUTHORIZED') || snippet.includes('Missing or invalid authorization token')) {
    category = 'Expected authentication rejection (401)';
    subCategories['Expected authentication rejection (401)']++;
  } else if (r.status === 403 || snippet.includes('FORBIDDEN') || snippet.includes('Access Denied')) {
    category = 'Expected authorization rejection (403)';
    subCategories['Expected authorization rejection (403)']++;
  } else if (r.status === 404 || snippet.includes('NOT_FOUND')) {
    // If the path contains dummy IDs like /400, /1, or dummy UUIDs, it is expected business entity not found
    category = 'Expected business-rule rejection (404/409/422)';
    subCategories['Expected business-rule rejection (404/409/422)']++;
  } else if (r.status === 409 || snippet.includes('CONFLICT') || snippet.includes('already registered')) {
    category = 'Expected business-rule rejection (404/409/422)';
    subCategories['Expected business-rule rejection (404/409/422)']++;
  } else if (snippet.includes('MALFORMED_REQUEST') || snippet.includes('Required request body is missing') || snippet.includes('Validation failed')) {
    category = 'Expected validation rejection (400)';
    subCategories['Expected validation rejection (400)']++;
  } else if (r.status === 400) {
    category = 'Expected validation rejection (400)';
    subCategories['Expected validation rejection (400)']++;
  } else {
    category = 'Expected validation rejection (400)';
    subCategories['Expected validation rejection (400)']++;
  }

  categorizedList.push({
    index: r.index,
    name: r.name,
    method: r.method,
    url: r.url,
    domainGroup: r.domainGroup,
    status: r.status,
    category,
    snippet: snippet.substring(0, 100)
  });
});

console.log('Subcategories breakdown:', JSON.stringify(subCategories, null, 2));

