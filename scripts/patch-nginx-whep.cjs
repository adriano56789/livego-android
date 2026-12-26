const { Client } = require('ssh2');

const HOST = process.env.VPS_HOST || '2.25.192.154';
const USER = process.env.VPS_USER || 'root';
const PASSWORD = process.env.VPS_PASSWORD || process.env.SENHA_VPS;

// A correção roda dentro do container do nginx.
// O comando é montado por junção de strings, sem heredoc.
const LSQ = String.fromCharCode(39); // '
const CMD = [
  'cat > /tmp/whep_fix.py',
  '<<' + LSQ + 'PYEOF' + LSQ,
  'import os, shutil, time',
  "p = '/etc/nginx/nginx.conf'",
  'if not os.path.exists(p):',
  "    print('AVISO: /etc/nginx/nginx.conf nao existe')",
  '    raise SystemExit(1)',
  "bak = p + '.bak-whep-inspector-' + time.strftime('%Y%m%d-%H%M%S')",
  'shutil.copy(p, bak)',
  "s = open(p, encoding='utf-8').read()",
  'old = ' + LSQ + '        location ^~ /rtc/v1/whep/ {' + LSQ + ' + chr(10) + ' + LSQ + '            proxy_pass http://srs_api/rtc/v1/whep/;' + LSQ,
  'new = ' + LSQ + '        location ^~ /rtc/v1/whep/ {' + LSQ + ' + chr(10) + ' + LSQ + '            # passa pelo whip-inspector para logar o offer/answer SDP' + LSQ + ' + chr(10) + ' + LSQ + '            proxy_pass http://whip-inspector:1991/rtc/v1/whep/;' + LSQ,
  'if old in s:',
  '    s = s.replace(old, new, 1)',
  "    open(p, 'w', encoding='utf-8').write(s)",
  "    print('OK: whep repassado pelo inspector; backup', bak)",
  'else:',
  "    print('AVISO: bloco whep nao encontrado')",
  'PYEOF',
  'python3 /tmp/whep_fix.py',
  "grep -n -A2 'location ^~ /rtc/v1/whep' /etc/nginx/nginx.conf | head -6",
  'nginx -t',
  'nginx -s reload',
  'echo RELOAD=$?',
].join('\n');

const conn = new Client();
conn.on('ready', () => {
  conn.exec('docker exec app-nginx sh -c ' + JSON.stringify(CMD), (err, stream) => {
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
    stream.end();
  });
}).connect({
  host: HOST,
  username: USER,
  password: PASSWORD,
  readyTimeout: 60000,
  keepaliveInterval: 15000,
});
