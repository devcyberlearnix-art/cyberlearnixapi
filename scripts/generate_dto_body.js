function generateSampleBody(dtoDetails) {
  if (!dtoDetails) return {};
  if (dtoDetails.isEnum) {
    return dtoDetails.values && dtoDetails.values.length > 0 ? dtoDetails.values[0] : '';
  }
  const obj = {};
  for (const f of (dtoDetails.fields || [])) {
    const name = f.name;
    const type = f.type;
    const isRequired = f.required;

    if (f.nested) {
      if (f.nested.isEnum) {
        obj[name] = f.nested.values && f.nested.values.length > 0 ? f.nested.values[0] : 'ACTIVE';
      } else {
        obj[name] = generateSampleBody(f.nested);
      }
      continue;
    }

    if (type.includes('List<') || type.includes('Set<')) {
      if (type.includes('String')) obj[name] = ['item1', 'item2'];
      else if (type.includes('Long') || type.includes('Integer')) obj[name] = [1, 2];
      else obj[name] = [];
    } else if (type === 'String') {
      const lower = name.toLowerCase();
      if (lower.includes('email')) obj[name] = 'user@example.com';
      else if (lower.includes('password') && lower.includes('confirm')) obj[name] = 'Password@123';
      else if (lower.includes('password')) obj[name] = 'Password@123';
      else if (lower.includes('phone') || lower.includes('mobile')) obj[name] = '9876543210';
      else if (lower.includes('first')) obj[name] = 'John';
      else if (lower.includes('last')) obj[name] = 'Doe';
      else if (lower.includes('code') && lower.includes('coupon')) obj[name] = 'WELCOME25';
      else if (lower.includes('code')) obj[name] = 'IN';
      else if (lower.includes('id') || lower.includes('uuid')) obj[name] = 'sample-uuid-1234';
      else if (lower.includes('url')) obj[name] = 'https://example.com/asset.png';
      else if (lower.includes('title')) obj[name] = 'Sample Title';
      else if (lower.includes('description')) obj[name] = 'Detailed description text.';
      else if (lower.includes('status')) obj[name] = 'ACTIVE';
      else obj[name] = 'sample ' + name;
    } else if (type === 'Integer' || type === 'int') {
      const lower = name.toLowerCase();
      if (lower.includes('page')) obj[name] = 0;
      else if (lower.includes('size')) obj[name] = 10;
      else if (lower.includes('discount')) obj[name] = 20;
      else obj[name] = 1;
    } else if (type === 'Long' || type === 'long') {
      obj[name] = 1;
    } else if (type === 'Double' || type === 'double' || type === 'Float' || type === 'BigDecimal') {
      const lower = name.toLowerCase();
      if (lower.includes('price') || lower.includes('amount') || lower.includes('total')) obj[name] = 99.99;
      else obj[name] = 10.5;
    } else if (type === 'Boolean' || type === 'boolean') {
      obj[name] = true;
    } else if (type.includes('LocalDate') || type.includes('LocalDateTime') || type.includes('Instant')) {
      obj[name] = '2026-11-05T00:00:00Z';
    } else if (type === 'Map' || type.includes('Map<')) {
      obj[name] = { key: 'value' };
    } else {
      obj[name] = {};
    }
  }
  return obj;
}

module.exports = { generateSampleBody };

