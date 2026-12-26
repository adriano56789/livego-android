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
  console.log('--- networks per container ---');
  console.log((await run('docker ps --format "{{.Names}}" | while read c; do echo "== $c"; docker inspect "$c" --format "{{range \$k,\$v := .NetworkSettings.Networks}}{{\$k}}={{range \$i,\$a := \$v.Aliases}}{{\$a}} {{end}}{{end}}" 2>/dev/null; done')).slice(0, 2000));
  console.log('\n--- srs/srs_api resolution in backend and nginx ---');
  console.log((await run('docker exec app-backend getent hosts srs srs_api; echo ---; docker exec app-nginx getent hosts srs srs_api')).slice(0, 1200));
  conn.end();
  process.exit(0);
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });