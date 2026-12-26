const { Client } = require('ssh2');
const fs = require('fs');

const PASSWORD = process.env.PASSWORD;
const conn = new Client();

const run = (cmd) => new Promise((res) => {
  conn.exec(cmd, (e, s) => {
    let o = '';
    s.on('data', (d) => { o += d.toString(); });
    s.on('close', () => res(o));
  });
});

conn.on('ready', async () => {
  console.log('--- app-srs API ---');
  console.log((await run('docker exec app-srs sh -c "wget -qO- -T5 http://127.0.0.1:1985/v1/streams/ | head -c 400"')).slice(0, 500));
  console.log('\n--- app-srs live stream ---');
  console.log((await run('docker exec app-srs sh -c "wget -qO- -T5 http://127.0.0.1:8080/live/livestream.m3u8 | head -c 300"')).slice(0, 400));
  console.log('\n--- app-srs conf listen 1935 ---');
  console.log((await run('docker exec app-srs sh -c "grep -n \"listen\" /usr/local/srs/conf/srs.conf | head -20"')).slice(0, 800));
  console.log('\n--- srs docker ps ---');
  console.log((await run('docker ps --format "{{.Names}} | {{.Image}} | {{.Ports}}"' )).slice(0, 1200));
  conn.end();
  process.exit(0);
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });