const http = require('http');
http.get('http://localhost:8025/api/v2/messages', res => {
  let b = ''; res.on('data', c => b += c);
  res.on('end', () => {
    const data = JSON.parse(b);
    const body = data.items[0].Content.Body;
    const match = body.match(/class=3D["']otp-box["'][^>]*>([\s\S]*?)<\/div>/i);
    if (match) {
      console.log('OTP raw:', JSON.stringify(match[1]));
      const digits = match[1].replace(/[^0-9]/g, '');
      console.log('Extracted OTP digits:', digits);
    } else {
      console.log('Could not find otp-box');
      const idx = body.indexOf('otp-box');
      console.log('Snippet around otp-box:', body.substring(idx - 50, idx + 200));
    }
  });
});

