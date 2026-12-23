// Deploy SOMENTE do app nativo Android (APK) via GitHub Actions.
// Escopo: /var/www/livego.lat/download/ (app.apk + versao nomeada + gz + app-version.json).
// NAO toca em containers, docker-compose.yml, .env, nginx/srs/livekit/coturn/ffmpeg,
// nem em index.html/players/assets do front-end ou backend/banco.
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
const REMOTE = (process.env.VPS_DEPLOY_PATH || '/var/www/livego.lat/download').replace(/\/+$/, '');
if (!/\/download$/.test(REMOTE)) {
  console.error('FALHA: VPS_DEPLOY_PATH deve apontar para o diretorio .../download (recebido: ' + REMOTE + ')');
  process.exit(1);
}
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

const baseOpts = { host: HOST, port: PORT, username: USER, readyTimeout: 90000, keepaliveInterval: 10000 };
// Tenta primeiro a chave SSH (se definida) e cai para senha se a auth falhar.
const authAttempts = [];
if (SSH_KEY) authAttempts.push({ privateKey: SSH_KEY, label: 'ssh-key' });
if (PASSWORD) authAttempts.push({ password: PASSWORD, label: 'password' });
if (!authAttempts.length) { console.error('FALHA: defina VPS_PASSWORD ou VPS_SSH_KEY'); process.exit(1); }

async function runDeploy(conn) {
  return new Promise((resolve, reject) => {
    conn.sftp(async (err, sftp) => {
      if (err) { reject(err); return; }
      const put = (data, r) => new Promise((res, rej) => {
        const ws = sftp.createWriteStream(`${REMOTE}/${r}`);
        let bytes = 0;
        ws.on('data', d => bytes += d.length);
        ws.on('close', () => { console.log(`   ok ${r} (${(bytes/1048576).toFixed(1)} MB)`); res(); });
        ws.on('error', rej);
        if (Buffer.isBuffer(data)) ws.end(data);
        else fs.createReadStream(data).pipe(ws);
      });
      const sh = (cmd) => new Promise((resolve2, reject2) => {
        conn.exec(cmd, (e, s) => {
          if (e) return reject2(e);
          let out = '';
          s.on('data', d => out += d.toString());
          s.stderr.on('data', d => out += d.toString());
          s.on('close', () => resolve2(out));
        });
      });
      try {
        console.log('[SSH] Conectado. Verificando diretorio de destino (sem alterar permissoes)...', REMOTE);
        console.log(await sh(`mkdir -p ${REMOTE} && ls -ld ${REMOTE}`));
        console.log('[SSH] Upload SOMENTE para', REMOTE, `(md5 ${md5})`);
        await put(copyTarget, apkName);
        await put(versionGz, 'app-version.json.gz');
        await put(Buffer.from(versionJsonText), 'app-version.json');
        console.log(await sh(`gzip -t ${REMOTE}/app-version.json.gz 2>/dev/null && gunzip -c ${REMOTE}/app-version.json.gz 2>/dev/null && echo`));
        console.log('[3] app.apk -> copia da versao nova (server-side, somente em download/)...');
        console.log(await sh(`cp ${REMOTE}/${apkName} ${REMOTE}/app.apk && chmod 644 ${REMOTE}/app.apk ${REMOTE}/app-version.json ${REMOTE}/app-version.json.gz && ls -la ${REMOTE}/${apkName} ${REMOTE}/app.apk ${REMOTE}/app-version.json ${REMOTE}/app-version.json.gz`));
        console.log('[4] Verificacao publica de producao (https://livego.lat/download/)...');
        const apkHttp = (await sh(`curl -sS -m 30 -o /dev/null -w '%{http_code}' https://livego.lat/download/app.apk 2>/dev/null`)).trim();
        console.log(`producao app.apk http=${apkHttp}`);
        if (apkHttp !== '200') throw new Error(`app.apk nao respondeu 200 em producao (http=${apkHttp})`);
        const versionPublic = (await sh(`curl -sS -m 30 https://livego.lat/download/app-version.json 2>/dev/null`)).trim();
        console.log(versionPublic);
        if (!versionPublic.includes(`"versionName":"${VERSION}"`)) {
          throw new Error('app-version.json de producao nao contem a versao publicada');
        }
        console.log(await sh(`md5sum ${REMOTE}/app.apk`));
        console.log('[5] Verificando arquivos publicados em', REMOTE);
        console.log(await sh(`ls -la ${REMOTE}/${apkName} ${REMOTE}/app.apk ${REMOTE}/app-version.json ${REMOTE}/app-version.json.gz`));
        console.log(`MD5 local : ${md5}`);
        console.log(`SHA256 local: ${sha256}`);
        console.log(`Versão: ${VERSION} (versionCode ${VERSION_CODE}) -> apk ${apkName}`);
        conn.end();
        resolve();
      } catch (e) { conn.end(); reject(e); }
    });
  });
}

async function connectWithRetry(attempts = 3) {
  let lastErr;
  for (let i = 1; i <= attempts; i++) {
    for (const auth of authAttempts) {
      const conn = new Client();
      try {
        await new Promise((resolve, reject) => {
          conn.on('ready', resolve);
          conn.on('error', reject);
          conn.connect({ ...baseOpts, ...(auth.privateKey ? { privateKey: auth.privateKey } : {}), ...(auth.password ? { password: auth.password } : {}) });
        });
        console.log(`[SSH] Autenticado via ${auth.label}`);
        return conn;
      } catch (e) {
        lastErr = e;
        console.error(`[SSH] Auth ${auth.label} falhou: ${e.message}`);
        try { conn.end(); } catch (_) {}
      }
    }
    if (i === attempts) throw lastErr;
    const delay = 5000 * i;
    console.log(`[SSH] Aguardando ${delay}ms antes de tentar novamente...`);
    await new Promise(r => setTimeout(r, delay));
  }
}

(async () => {
  let conn;
  try {
    conn = await connectWithRetry(3);
    await runDeploy(conn);
  } catch (e) {
    console.error('FALHA:', e.message);
    try { if (conn) conn.end(); } catch (_) {}
    process.exit(1);
  }
})();