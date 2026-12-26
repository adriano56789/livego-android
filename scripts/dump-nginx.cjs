const { Client } = require('ssh2');
const fs = require('fs');

const PASSWORD = process.env.PASSWORD;
const conn = new Client();

conn.on('ready', () => {
  conn.exec('docker exec app-nginx cat /etc/nginx/nginx.conf', (e, s) => {
    let o = '';
    s.on('data', (d) => { o += d.toString(); });
    s.on('close', () => {
      fs.writeFileSync('C:/Users/adria/AppData/Local/Temp/nginx.dump', o);
      console.log('lines:', o.split('\n').length);
      conn.end();
      process.exit(0);
    });
  });
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });