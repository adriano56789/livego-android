/**
 * cleanup-lives-ci.cjs — limpeza das transmissoes de teste/fantasma na VPS.
 *
 * - Roda mongosh no container app-mongodb marcando todos os cards/streamers/
 *   usuarios como encerrados (isLive=false) e limpa presenca/sessoes efemeras.
 * - O feed atual usa LiveKit, nao mais o SRS. Nao ha publicacao para derrubar.
 *   recriar os cards a partir de streams presas.
 * - Nao toca no jar do backend nem em containers.
 *
 * Env (secrets do GitHub): VPS_HOST, VPS_PORT, VPS_USER,
 *   SENHA_VPS/VPS_PASSWORD, VPS_DEPLOY_PATH, MONGODB_USER/PASSWORD/NAME/AUTH_SOURCE
 */
const { Client } = require('ssh2');
const path = require('path');

const HOST = process.env.VPS_HOST;
const PORT = Number(process.env.VPS_PORT || 22);
const USER = process.env.VPS_USER || process.env.VPS_USERNAME || 'root';
const PASSWORD = process.env.VPS_PASSWORD || process.env.SENHA_VPS;

if (!HOST) { console.error('FALHA: secret VPS_HOST nao definido'); process.exit(1); }
if (!PASSWORD) { console.error('FALHA: defina o secret SENHA_VPS ou VPS_PASSWORD'); process.exit(1); }

const DB_USER = process.env.MONGODB_USER || 'admin';
const DB_PASS = process.env.MONGODB_PASSWORD || 'adriano123';
const DB_NAME = process.env.MONGODB_NAME || 'api';
const DB_AUTH = process.env.MONGODB_AUTH_SOURCE || 'admin';

const BACKEND = path.resolve(__dirname, '..');
const REMOTE_DIR = process.env.VPS_DEPLOY_PATH || '/app/livego-backend-kotlin';
const CLEANUP_JS = path.join(BACKEND, 'scripts', 'mongo-cleanup-lives.js');

const enc = encodeURIComponent;
const AUTH = `mongodb://${enc(DB_USER)}:${enc(DB_PASS)}@localhost:27017/${enc(DB_NAME)}?authSource=${enc(DB_AUTH)}`;
const sq = s => `'${String(s).replace(/'/g, `'\\''`)}'`;

const conn = new Client();
const timer = setTimeout(() => { console.log('[TIMEOUT] limpeza excedeu 15min'); process.exit(1); }, 900000);

conn.on('ready', () => {
  conn.sftp(async (err, sftp) => {
    if (err) { console.error('SFTP:', err.message); process.exit(1); }
    const put = (l, r) => new Promise((res, rej) => {
      console.log('   upload', path.basename(l));
      sftp.fastPut(l, r, e => e ? rej(e) : res());
    });
    const sh = (cmd, timeoutMs = 300000) => new Promise((resolve, reject) => {
      let done = false;
      const t = setTimeout(() => {
        if (done) return;
        done = true;
        resolve({ out: 'TIMEOUT after ' + timeoutMs + 'ms', code: 124 });
      }, timeoutMs);
      conn.exec(cmd, (e, s) => {
        if (e) { clearTimeout(t); if (!done) { done = true; reject(e); } return; }
        let out = '';
        s.on('data', d => out += d.toString());
        s.stderr.on('data', d => out += d.toString());
        s.on('close', (code) => { if (!done) { done = true; clearTimeout(t); resolve({ out, code }); } });
      });
    });
    try {
      await put(CLEANUP_JS, '/tmp/_mongo_cleanup_lives.js');

      console.log('[1] Limpando transmissoes ao vivo no MongoDB...');
      let r = await sh(`
set -e
docker cp /tmp/_mongo_cleanup_lives.js app-mongodb:/tmp/_mongo_cleanup_lives.js
docker exec app-mongodb mongosh ${sq(AUTH)} --quiet --file /tmp/_mongo_cleanup_lives.js
docker exec app-mongodb rm -f /tmp/_mongo_cleanup_lives.js || true
rm -f /tmp/_mongo_cleanup_lives.js
`, 300000);
      console.log(r.out);
      if (r.code !== 0) throw new Error('limpeza do MongoDB falhou (code=' + r.code + ')');

      console.log('[2] O feed agora usa LiveKit; nao ha mais o SRS para derrubar.');

      console.log('[3] Conferindo feed publico (/api/streams e /api/api/live/cards)...');
      r = await sh(`
curl -s -m 15 'https://api.livego.lat/api/streams?isLive=true&limit=5' | head -c 400; echo
curl -s -m 15 'https://api.livego.lat/api/api/live/cards' | head -c 400; echo
`, 60000);
      console.log(r.out);

      console.log('[4] Limpeza concluida.');
      clearTimeout(timer);
      conn.end();
      process.exit(0);
    } catch (e) {
      console.error('ERRO:', e.message || e);
      clearTimeout(timer);
      conn.end();
      process.exit(1);
    }
  });
});

conn.on('error', (e) => { console.error('SSH erro:', e.message); clearTimeout(timer); process.exit(1); });
conn.connect({ host: HOST, port: PORT, username: USER, password: PASSWORD, readyTimeout: 120000, keepaliveInterval: 15000, keepaliveCountMax: 200 });
