const { spawn } = require('child_process');
const path = require('path');

const exePath = 'C:\\Users\\SHIVASAI\\AppData\\Local\\insomnia\\app-13.4.0\\Insomnia.exe';
console.log('Spawning Insomnia at:', exePath);

const child = spawn(exePath, [], {
  detached: true,
  stdio: 'ignore'
});
child.unref();

console.log('Spawned with PID:', child.pid);
setTimeout(() => {
  const { execSync } = require('child_process');
  const tasklist = execSync('tasklist').toString();
  const isRunning = tasklist.toLowerCase().includes('insomnia');
  console.log('Is Insomnia in tasklist after 2 seconds?', isRunning);
  process.exit(0);
}, 2500);

