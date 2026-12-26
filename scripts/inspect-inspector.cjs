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
  console.log('--- inspect app-signaling ---');
  console.log((await run('docker inspect app-signaling --format "image={{.Config.Image}} ports={{json .NetworkSettings.Ports}} ip={{range .NetworkSettings.Networks}}{{.IPAddress}} {{end}}"')).slice(0, 800));
  console.log('\n--- inspect app-srs ---');
  console.log((await run('docker inspect app-srs --format "image={{.Config.Image}} ip={{range .NetworkSettings.Networks}}{{.IPAddress}} {{end}}"' )).slice(0, 800));
  console.log('\n--- whip-inspector env ---');
  console.log((await run('docker inspect app-whip-inspector --format "{{json .Config.Env}}"')).slice(0, 1200));
  console.log('\n--- docker ps srs ---');
  console.log((await run('docker ps --format "{{.Names}} | {{.Image}}"')).slice(0, 800));
  conn.end();
  process.exit(0);
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });