const http = require('http');
const https = require('https');
const fs = require('fs');
const { URL } = require('url');

const TARGET = 'https://livego.lat';
const PORT = 8099;
const LOG_FILE = 'request-inspector.log';

function log(line) {
  const ts = new Date().toISOString();
  const full = `[${ts}] ${line}`;
  console.log(full);
  fs.appendFileSync(LOG_FILE, full + '\n');
}

const server = http.createServer((req, res) => {
  let body = '';
  req.on('data', (c) => { body += c; });
  req.on('end', () => {
    log(`${req.method} ${req.url}`);
    log(`  headers: ${JSON.stringify(req.headers)}`);
    if (body) log(`  body: ${body.slice(0, 2000)}`);

    const targetUrl = new URL(req.url, TARGET);
    const options = {
      hostname: targetUrl.hostname,
      port: 443,
      path: targetUrl.pathname + targetUrl.search,
      method: req.method,
      headers: { ...req.headers, host: targetUrl.hostname },
    };

    const proxyReq = https.request(options, (proxyRes) => {
      let respBody = '';
      proxyRes.on('data', (c) => { respBody += c; });
      proxyRes.on('end', () => {
        log(`  -> ${proxyRes.statusCode} ${respBody.slice(0, 500)}`);
      });
      res.writeHead(proxyRes.statusCode, proxyRes.headers);
      proxyRes.pipe(res);
    });

    proxyReq.on('error', (e) => {
      log(`  proxy error: ${e.message}`);
      res.writeHead(502);
      res.end('proxy error');
    });

    if (body) proxyReq.write(body);
    proxyReq.end();
  });
});

server.listen(PORT, '0.0.0.0', () => {
  log(`Request inspector running on http://0.0.0.0:${PORT} -> ${TARGET}`);
  log(`Open http://localhost:${PORT} in browser or point app to this host.`);
});
