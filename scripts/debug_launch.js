const { spawn } = require('child_process');

const exePath = 'C:\\Users\\SHIVASAI\\AppData\\Local\\insomnia\\app-13.4.0\\Insomnia.exe';
const child = spawn(exePath, [], {
  stdio: ['pipe', 'pipe', 'pipe']
});

child.stdout.on('data', d => console.log('STDOUT:', d.toString()));
child.stderr.on('data', d => console.log('STDERR:', d.toString()));
child.on('exit', (code, sig) => console.log('EXIT code:', code, 'signal:', sig));

