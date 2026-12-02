const { execSync } = require('child_process');

try {
  const pids = execSync('powershell -NoProfile -Command "Get-Process -Name *insomnia* -ErrorAction SilentlyContinue | Select-Object -Property Id, ProcessName, MainWindowTitle | ConvertTo-Json"').toString();
  console.log('Insomnia Processes:');
  console.log(pids.trim() || 'No insomnia processes found.');
} catch(e) {
  console.error('Error:', e.message);
}

