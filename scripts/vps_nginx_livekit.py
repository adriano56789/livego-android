import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

NGINX_CONF = r"""
    # Servidor HTTPS para LiveKit (SFU de voz, chamadas e transmissão)
    server {
        listen 443 ssl;
        server_name sfu.livego.lat;

        ssl_certificate /etc/letsencrypt/live/sfu.livego.lat/fullchain.pem;
        ssl_certificate_key /etc/letsencrypt/live/sfu.livego.lat/privkey.pem;

        ssl_protocols TLSv1.2 TLSv1.3;
        ssl_ciphers HIGH:!aNULL:!MD5;

        # WS para sinalização (LiveKit uses wss://sfu.livego.lat)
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
            proxy_send_timeout 86400s;
            proxy_buffering off;
        }
    }
"""


def run(cmd, timeout=600):
    print("$", cmd[:300])
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if out.strip():
        print(out[:1500])
    if err.strip():
        print("ERR:", err[:1000])
    return out, err


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)

CONF_PATH = "/app/livego-backend-kotlin/nginx/conf/livekit-sfu.conf"
run(f"cat > {CONF_PATH} <<'NKEOF'\r\n{NGINX_CONF}\r\nNKEOF")
run(f"cat {CONF_PATH}")

# Remove the old block that puts sfu.livego.lat on the SRS server (line 61)
# and let the new block handle it. We keep rtc/srs on the SRS server.
run(
    "python3 - <<'PY'\n"
    "p='/app/livego-backend-kotlin/nginx/conf/nginx.conf'\n"
    "s=open(p).read()\n"
    "s=s.replace('server_name rtc.livego.lat srs.livego.lat sfu.livego.lat;',\n"
    "            'server_name rtc.livego.lat srs.livego.lat;')\n"
    "open(p,'w').write(s)\n"
    "PY"
)
run("cp /app/livego-backend-kotlin/nginx/conf/nginx.conf /app/livego-backend-kotlin/nginx/conf/nginx.conf.bak-livekit")
run(f"cat {CONF_PATH} >> /app/livego-backend-kotlin/nginx/conf/nginx.conf")

# Insert the new block before the final closing brace of http { ... }
run(
    "python3 - <<'PY'\n"
    "p='/app/livego-backend-kotlin/nginx/conf/nginx.conf'\n"
    "s=open(p).read()\n"
    "block=open('/app/livego-backend-kotlin/nginx/conf/livekit-sfu.conf').read()\n"
    "idx=s.rstrip().rfind('}')\n"
    "s=s[:idx]+block+'\\n'+s[idx:]\n"
    "open(p,'w').write(s)\n"
    "PY"
)
run("docker exec app-nginx nginx -t 2>&1")
run("docker exec app-nginx nginx -s reload 2>&1")

c.close()