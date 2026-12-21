// PROIBIDO: deploy manual na VPS. TODO deploy DEVE passar pelo GitHub Actions.
// PROIBIDO: criar configuracao personalizada na VPS.
// Deploy do APK LiveGo para a VPS (app.apk + versao nomeada + gz + app-version.json)
// Versao CI: credenciais via variaveis de ambiente (nao depende de projeto irmao).
const { Client } = require('ssh2');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { gzipSync } = require('zlib');

const HOST = process.env.VPS_HOST || process.env.HOST || '2.25.192.154';
const PORT = Number(process.env.VPS_PORT || 22);
const USER = process.env.VPS_USER || process.env.VPS_USERNAME || process.env.USER || 'root';
const PASSWORD = process.env.VPS_PASSWORD || process.env.SENHA_VPS;
const SSH_KEY = process.env.VPS_SSH_KEY;

if (!HOST) { console.error('FALHA: VPS_HOST nao definido'); process.exit(1); }
if (!PASSWORD && !SSH_KEY) { console.error('FALHA: defina VPS_PASSWORD ou VPS_SSH_KEY'); process.exit(1); }

const DIR = path.resolve(process.cwd(), 'app/build/outputs/apk/release');
const REMOTE = process.env.VPS_DEPLOY_PATH || '/var/www/livego.lat/download';
const APK_SRC = path.join(DIR, 'app-release.apk');
if (!fs.existsSync(APK_SRC)) { console.error('FALHA: ' + APK_SRC); process.exit(1); }

// Versao: env ou parse do build.gradle.kts
function parseGradle(key) {
  try {
    const g = fs.readFileSync('app/build.gradle.kts', 'utf8');
    const re = key === 'versionCode'
      ? /versionCode\s*=\s*(\d+)/
      : /versionName\s*=\s*"([^"]+)"/;
    const m = g.match(re);
    if (!m) return null;
    return m[1];
  } catch (e) { return null; }
}
const rawVersion = (process.env.DEPLOY_VERSION || '').trim();
const VERSION = (/^\d+\.\d+/.test(rawVersion) ? rawVersion : (parseGradle('versionName') || '2.0.0'));
const NAME = process.env.DEPLOY_NAME || 'LiveGo';
const NOTES = process.env.DEPLOY_NOTES || 'Atualização publicada automaticamente.';
const rawVersionCode = String(process.env.DEPLOY_VERSION_CODE || '').trim();
const VERSION_CODE = Number((/^\d+$/.test(rawVersionCode) ? rawVersionCode : null) || parseGradle('versionCode') || 0);
if (!VERSION_CODE) { console.error('FALHA: informe DEPLOY_VERSION_CODE'); process.exit(1); }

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
const connectOpts = { host: HOST, port: PORT, username: USER, readyTimeout: 30000 };
if (SSH_KEY) connectOpts.privateKey = SSH_KEY;
else connectOpts.password = PASSWORD;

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
  .connect(connectOpts);