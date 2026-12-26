const { Client } = require('ssh2');

const HOST = '2.25.192.154';
const USER = 'root';
const PASSWORD = process.env.PASSWORD;

// Troca o upstream do WHIP e do WHEP para o whip-inspector.
// Tudo com sed: o nginx:alpine não tem python.
const SCRIPT = [
  "P=/etc/nginx/nginx.conf",
  "BK=$P.bak-whep-inspector-$(date +%Y%m%d-%H%M%S)",
  "cp -a $P $BK || true",
  "echo BAK=$BK",
  "sed -i 's|proxy_pass http://srs_api/rtc/v1/whep/;|proxy_pass http://whip-inspector:1991/rtc/v1/whep/;|' $P",
  "sed -i 's|proxy_pass http://srs_api/rtc/v1/whip/;|proxy_pass http://whip-inspector:1991/rtc/v1/whip/;|' $P",
  "grep -n 'proxy_pass http://whip-inspector:1991/rtc/v1/whep/' $P",
  "grep -n 'proxy_pass http://whip-inspector:1991/rtc/v1/whip/' $P",
  "nginx -t",
  "nginx -s reload",
  "sleep 1",
  "echo RELOAD_OK",
].join('\n');

const conn = new Client();
conn.on('ready', () => {
  conn.exec('docker exec -i app-nginx sh -s', (err, stream) => {
    if (err) { console.error('exec:', err.message); conn.end(); process.exit(1); }
    let out = '';
    stream.on('data', (d) => { out += d.toString(); });
    stream.stderr.on('data', (d) => { out += d.toString(); });
    stream.on('close', (code) => {
      console.log(out);
      console.log('EXIT=' + code);
      conn.end();
      process.exit(code || 0);
    });
    stream.end(SCRIPT + '\n');
  });
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: HOST, username: USER, password: PASSWORD, readyTimeout: 60000 });