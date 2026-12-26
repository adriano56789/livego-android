const { Client } = require('ssh2');
const PASSWORD = 'MshrUfZrh09hWr#';
const cmd = process.argv.slice(2).join(' ');
const conn = new Client();
conn.on('ready', () => {
  conn.exec(cmd, (e, s) => {
    let o = ''; s.on('data', d => o += d.toString()); s.stderr.on('data', d => o += d.toString());
    s.on('close', () => { console.log(o); conn.end(); process.exit(0); });
  });
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });
