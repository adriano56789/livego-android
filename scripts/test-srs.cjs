const { Client } = require('ssh2');

const PASSWORD = process.env.PASSWORD;

const SDP = [
  'v=0',
  'o=- 4611731400430051336 2 IN IP4 127.0.0.1',
  's=-',
  't=0 0',
  'a=group:BUNDLE 0 1',
  'm=video 9 UDP/TLS/RTP/SAVPF 96',
  'c=IN IP4 0.0.0.0',
  'a=rtcp:9 IN IP4 0.0.0.0',
  'a=ice-ufrag:abcd',
  'a=ice-pwd:efghijklmnopqrstuvwxyz1234567890',
  'a=ice-options:trickle',
  'a=fingerprint:sha-256 AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99',
  'a=setup:actpass',
  'a=mid:0',
  'a=sendonly',
  'a=rtcp-mux',
  'a=rtpmap:96 H264/90000',
  'a=fmtp:96 packetization-mode=1',
  'm=audio 9 UDP/TLS/RTP/SAVPF 97',
  'c=IN IP4 0.0.0.0',
  'a=rtcp:9 IN IP4 0.0.0.0',
  'a=ice-ufrag:abcd',
  'a=ice-pwd:efghijklmnopqrstuvwxyz1234567890',
  'a=ice-options:trickle',
  'a=mid:1',
  'a=sendonly',
  'a=rtcp-mux',
  'a=rtpmap:97 opus/48000/2',
  '',
].join('\r\n');

const conn = new Client();

const run = (cmd, stdin) => new Promise((res) => {
  conn.exec(cmd, (e, s) => {
    let o = '';
    s.on('data', (d) => { o += d.toString(); });
    s.stderr.on('data', (d) => { o += d.toString(); });
    s.on('close', () => res(o));
    if (stdin) s.end(stdin);
  });
});

conn.on('ready', async () => {
  console.log('--- upload offer inside app-srs via stdin ---');
  console.log(await run('docker exec -i app-srs sh -c "cat > /tmp/in.sdp && wc -c /tmp/in.sdp"', SDP));

  console.log('\n--- app-srs direct WHIP ---');
  console.log(await run('docker exec app-srs sh -c "curl -s -o /tmp/r1 -w \'%{http_code}\' -X POST \'http://127.0.0.1:1985/rtc/v1/whip/?app=live&stream=livestream\' -H \'Content-Type: application/sdp\' --data-binary @/tmp/in.sdp; echo; head -c 400 /tmp/r1"'));

  console.log('\n--- nginx /api/rtc/v1/whip/ ---');
  console.log(await run('curl -s -o /tmp/resp.txt -w "HTTP=%{http_code}\\n" -X POST "https://livego.lat/api/rtc/v1/whip/?app=live&stream=livestream" -H "Content-Type: application/sdp" --data-binary @/tmp/in.sdp; echo BODY:; head -c 400 /tmp/resp.txt'));

  console.log('\n--- nginx /rtc/v1/whip/ ---');
  console.log(await run('curl -s -o /tmp/resp2.txt -w "HTTP=%{http_code}\\n" -X POST "https://rtc.livego.lat/rtc/v1/whip/?app=live&stream=livestream" -H "Content-Type: application/sdp" --data-binary @/tmp/in.sdp; echo BODY:; head -c 400 /tmp/resp2.txt'));

  conn.end();
  process.exit(0);
});
conn.on('error', (e) => { console.error('AUTH:', e.message); process.exit(1); });
conn.connect({ host: '2.25.192.154', username: 'root', password: PASSWORD, readyTimeout: 60000 });