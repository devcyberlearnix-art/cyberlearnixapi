const http = require('http');

http.get('http://localhost:8025/api/v2/messages?limit=10', res => {
  let d = '';
  res.on('data', c => d += c);
  res.on('end', () => {
    const j = JSON.parse(d);
    for (let i = 0; i < j.items.length; i++) {
      const m = j.items[i];
      const body = m.Content.Body;
      const match = body.match(/class=3D["']otp-box["'][^>]*>([\s\S]*?)<\/div>/i);
      if (match) {
        const rawOtp = match[1].replace(/[^0-9]/g, '');
        console.log(`Msg ${i}: To: ${JSON.stringify(m.To[0])} -> Extracted OTP: ${rawOtp}`);
      }
    }
  });
});

