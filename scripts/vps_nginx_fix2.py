import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

CONF = "/app/livego-backend-kotlin/nginx/conf/nginx.conf"
BAK = "/app/livego-backend-kotlin/nginx/conf/nginx.conf.bak-inspector-20261224-160649"

BLOCK = """    # Servidor HTTPS para LiveKit (SFU de voz, chamadas e transmissao)
    server {
        listen 443 ssl;
        server_name sfu.livego.lat;

        ssl_certificate /etc/letsencrypt/live/sfu.livego.lat/fullchain.pem;
        ssl_certificate_key /etc/letsencrypt/live/sfu.livego.lat/privkey.pem;

        ssl_protocols TLSv1.2 TLSv1.3;

        location / {
            proxy_pass http://app-livekit:7880;
            proxy_http_version 1.1;
            proxy_set_header Upgrade $http_upgrade;
            proxy_set_header Connection "upgrade";
            proxy_set_header Host $http_host;
            proxy_set_header X-Real-IP $remote_addr;
            proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
            proxy_set_header X-Forwarded-Proto $scheme;
            proxy_read_timeout 86400s;
            proxy_buffering off;
        }
    }
"""


def run(cmd, timeout=600):
    print("$", cmd[:250])
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if out.strip():
        print(out[:1200])
    if err.strip():
        print("ERR:", err[:1200])
    return out, err


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)

# Restore the last good config.
run(f"cp {BAK} {CONF}")

# Point SRS upstreams at the whip-inspector (the only media service left),
# so nginx -t passes without the SRS containers.
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    "s=open(p).read()\n"
    "s=s.replace('server srs:1985;', 'server app-whip-inspector:1991;')\n"
    "s=s.replace('server srs:8080;', 'server app-whip-inspector:1991;')\n"
    "s=s.replace('server signaling:1989;', 'server app-whip-inspector:1991;')\n"
    "open(p,'w').write(s)\n"
    "PY"
)

# Remove any earlier LiveKit block, then add exactly one before the final '}'.
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    "s=open(p).read()\n"
    "s=s.replace('server_name sfu.livego.lat;', 'server_name __none__;')\n"
    "open(p,'w').write(s)\n"
    "PY"
)
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    f"block={BLOCK!r}\n"
    "s=open(p).read()\n"
    "idx=s.rstrip().rfind('}')\n"
    "s=s[:idx]+block+'\\n'+s[idx:]\n"
    "open(p,'w').write(s)\n"
    "PY"
)

run("docker exec app-nginx nginx -t 2>&1")
run("docker exec app-nginx nginx -s reload 2>&1")
run("curl -s -o /dev/null -w 'sfu: %{http_code}\\n' -k https://sfu.livego.lat/ 2>&1")
run("curl -s -o /dev/null -w 'api: %{http_code}\\n' -k https://livego.lat/api/pandablue/status 2>&1")

c.close()