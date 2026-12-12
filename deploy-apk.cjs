// Deploy do APK LiveGo para a VPS (app.apk + versão nomeada + gz + app-version.json)
const { Client } = require('C:/Users/adria/OneDrive/Documentos/Área de Trabalho/front-end-1/node_modules/ssh2');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const FRONT_DEPLOY = 'C:/Users/adria/OneDrive/Documentos/Área de Trabalho/front-end-1/scripts/deploy.cjs';
const deploySrc = fs.readFileSync(FRONT_DEPLOY, 'utf8');
const HOST = (deploySrc.match(/const HOST = '([^']+)'/) || [])[1];
const PASSWORD = (deploySrc.match(/const PASSWORD = '([^']+)'/) || [])[1];
if (!HOST || !PASSWORD) { console.error('FALHA: credenciais'); process.exit(1); }

const DIR = 'C:/Users/adria/keystore-livego';
const REMOTE = '/var/www/livego.lat/download';
const VERSION = '2.0.14';
const FILES = [
  [`app-${VERSION}.apk`, `app-${VERSION}.apk`],
  [`app-${VERSION}.apk.gz`, 'app.apk.gz'],
  ['app-version.json', 'app-version.json'],
  ['app-version.json.gz', 'app-version.json.gz'],
];

const conn = new Client();
conn.on('ready', () => {
  conn.sftp(async (err, sftp) => {
    if (err) { console.error('SFTP:', err.message); process.exit(1); }
    const put = (l, r) => new Promise((res, rej) => {
      const rs = fs.createReadStream(path.join(DIR, l));
      const ws = sftp.createWriteStream(`${REMOTE}/${r}`);
      let bytes = 0;
      rs.on('data', d => bytes += d.length);
      ws.on('close', () => { console.log(`   ✔ ${r} (${(bytes/1048576).toFixed(1)} MB)`); res(); });
      ws.on('error', rej);
      rs.pipe(ws);
    });
    const sh = (cmd) => new Promise((resolve, reject) => {
      conn.exec(cmd, (e, s) => {
        if (e) return reject(e);
        let out = '';
        s.on('data', d => out += d.toString());
        s.stderr.on('data', d => out += d.toString());
        s.on('close', () => resolve(out));
      });
    });
    try {
      console.log('[SSH] Conectado. Upload para', REMOTE);
      for (const [l, r] of FILES) await put(l, r);
      // app.apk = mesma cópia da versão nova (para não subir 2x)
      console.log('[3] app.apk -> copia local da versão nova...');
      const out = await sh(`cp ${REMOTE}/app-${VERSION}.apk ${REMOTE}/app.apk && ls -la ${REMOTE}/`);
      console.log(out);
      console.log('[4] Verificação HTTP...');
      const http = await sh(
        `curl -skI https://livego.lat/download/app.apk | grep -iE 'HTTP/|content-length' && ` +
        `curl -sk https://livego.lat/download/app-version.json && echo && ` +
        `md5sum ${REMOTE}/app.apk`
      );
      console.log(http);
      console.log('MD5 local :', crypto.createHash('md5').update(fs.readFileSync(path.join(DIR, `app-${VERSION}.apk`))).digest('hex'));
      console.log('\n✅ Deploy concluído.');
      conn.end();
    } catch (e) { console.error('FALHA:', e.message); conn.end(); process.exit(1); }
  });
}).on('error', e => { console.error('[SSH] Erro:', e.message); process.exit(1); })
  .connect({ host: HOST, port: 22, username: 'root', password: PASSWORD, readyTimeout: 30000 });
