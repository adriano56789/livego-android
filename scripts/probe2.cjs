const { Client } = require('ssh2');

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
  console.log('--- srs log (tail 40) ---');
  console.log((await run('docker logs app-srs 2>&1 | tail -40')).slice(0, 3000));
  console.log('\n--- srs curl verbose ---');
  console.log((await run('docker exec app-srs sh -c "wget -S -O - -T5 http://127.0.0.1:1985/v1/streams/ 2>&1 | head -30"')).slice(0, 1500));
  conn.end();
  process.exit(0);
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });