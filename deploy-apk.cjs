// Deploy do APK LiveGo para a VPS (app.apk + versão nomeada + gz + app-version.json)
const { Client } = require('C:/Users/adria/OneDrive/Documentos/Área de Trabalho/front-end-1/node_modules/ssh2');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { gzipSync } = require('zlib');

const FRONT_DEPLOY = 'C:/Users/adria/OneDrive/Documentos/Área de Trabalho/front-end-1/scripts/deploy.cjs';
const deploySrc = fs.readFileSync(FRONT_DEPLOY, 'utf8');
const HOST = (deploySrc.match(/const HOST = '([^']+)'/) || [])[1];
const PASSWORD = (deploySrc.match(/const PASSWORD = '([^']+)'/) || [])[1];
if (!HOST || !PASSWORD) { console.error('FALHA: credenciais'); process.exit(1); }

const DIR = 'C:/Users/adria/OneDrive/Documentos/Área de Trabalho/livego-android/app/build/outputs/apk/release';
const REMOTE = '/var/www/livego.lat/download';
// O build sai como app-release.apk; copia para o nome por versão.
const APK_SRC = path.join(DIR, 'app-release.apk');
if (!fs.existsSync(APK_SRC)) { console.error('FALHA: ' + APK_SRC); process.exit(1); }

const VERSION = process.argv[2] || '2.0.17';
const NAME = process.argv[3] || 'LiveGo';
const NOTES = process.argv[4] || 'Atualização publicada pela VPS.';
const VERSION_CODE = Number(process.argv[5] || 0);
if (!VERSION_CODE) { console.error('FALHA: informe o versionCode (5º argumento)'); process.exit(1); }

const apkName = `app-${VERSION}.apk`;
const copyTarget = path.join(DIR, apkName);
fs.copyFileSync(APK_SRC, copyTarget);
const md5 = crypto.createHash('md5').update(fs.readFileSync(copyTarget)).digest('hex');
const sha256 = crypto.createHash('sha256').update(fs.readFileSync(copyTarget)).digest('hex');
const size = fs.statSync(copyTarget).size;
const versionJson = {
  versionCode: VERSION_CODE,
  versionName: VERSION,
  apkUrl: `https://livego.lat/download/${apkName}`,
  md5,
  sha256,
  size,
  mandatory: false,
  releaseNotes: NOTES,
};
const versionJsonText = JSON.stringify(versionJson) + '\n';
const versionGz = Buffer.from(gzipSync(versionJsonText));

const conn = new Client();
conn.on('ready', () => {
  conn.sftp(async (err, sftp) => {
    if (err) { console.error('SFTP:', err.message); process.exit(1); }
    const put = (data, r) => new Promise((res, rej) => {
      const ws = sftp.createWriteStream(`${REMOTE}/${r}`);
      let bytes = 0;
      ws.on('data', d => bytes += d.length);
      ws.on('close', () => { console.log(`   ok ${r} (${(bytes/1048576).toFixed(1)} MB)`); res(); });
      ws.on('error', rej);
      if (Buffer.isBuffer(data)) ws.end(data);
      else fs.createReadStream(data).pipe(ws);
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
      console.log('[SSH] Conectado. Upload para', REMOTE, `(md5 ${md5})`);
      await put(copyTarget, apkName);
      await put(versionGz, 'app-version.json.gz');
      await put(Buffer.from(versionJsonText), 'app-version.json');
      console.log(await sh(`gzip -t ${REMOTE}/app-version.json.gz && gunzip -c ${REMOTE}/app-version.json.gz && echo`));
      console.log('[3] app.apk -> copia da versao nova (server-side)...');
      console.log(await sh(`cp ${REMOTE}/${apkName} ${REMOTE}/app.apk && ls -la ${REMOTE}/${apkName} ${REMOTE}/app.apk`));
      console.log('[4] Verificação HTTP...');
      const http = await sh(
        `curl -skI https://livego.lat/download/app.apk | grep -iE 'HTTP/|content-length' && ` +
        `curl -sk https://livego.lat/download/app-version.json && echo && ` +
        `md5sum ${REMOTE}/app.apk`
      );
      console.log(http);
      console.log(`MD5 local : ${md5}`);
      console.log(`SHA256 local: ${sha256}`);
      console.log(`Versão: ${VERSION} (versionCode ${VERSION_CODE}) -> apk ${apkName}`);
      conn.end();
    } catch (e) { console.error('FALHA:', e.message); conn.end(); process.exit(1); }
  });
}).on('error', e => { console.error('[SSH] Erro:', e.message); process.exit(1); })
  .connect({ host: HOST, port: 22, username: 'root', password: PASSWORD, readyTimeout: 30000 });
