import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

CONF = "/app/livego-backend-kotlin/nginx/conf/nginx.conf"
BAK = "/app/livego-backend-kotlin/nginx/conf/nginx.conf.bak-pre-livekit"

# LiveKit block: standalone server for sfu.livego.lat, inside http { }.
BLOCK = r"""
    # Servidor HTTPS para LiveKit (SFU de voz, chamadas e transmissão)
    server {
        listen 443 ssl;
        server_name sfu.livego.lat;

        ssl_certificate /etc/letsencrypt/live/sfu.livego.lat/fullchain.pem;
        ssl_certificate_key /etc/letsencrypt/live/sfu.livego.lat/privkey.pem;

        ssl_protocols TLSv1.2 TLSv1.3;
        ssl_ciphers HIGH:!aNULL:!MD5;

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
        print(out[:2000])
    if err.strip():
        print("ERR:", err[:1500])
    return out, err


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)

# 1) Restore the last known-good config (before my edits).
run(f"cp {BAK} {CONF}")

# 2) Make sure the 80->https redirect and rtc/srs server no longer list sfu.
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    "s=open(p).read()\n"
    "s=s.replace('server_name livego.lat www.livego.lat api.livego.lat sfu.livego.lat srs.livego.lat rtc.livego.lat;',\n"
    "            'server_name livego.lat www.livego.lat api.livego.lat srs.livego.lat rtc.livego.lat;')\n"
    "s=s.replace('server_name rtc.livego.lat srs.livego.lat sfu.livego.lat;',\n"
    "            'server_name rtc.livego.lat srs.livego.lat;')\n"
    "open(p,'w').write(s)\n"
    "PY"
)

# 3) Remove any leftover LiveKit block, then append exactly one before final '}'.
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    "s=open(p).read()\n"
    "start=s.find('Servidor HTTPS para LiveKit')\n"
    "if start!=-1:\n"
    "    # cut from the comment to the matching end of that server block\n"
    "    end=s.find('\\n    }\\n', start)\n"
    "    s=s[:start]+s[end+6:]\n"
    "open(p,'w').write(s)\n"
    "PY"
)

# 4) Append the single LiveKit block before the last closing brace (end of http).
run(
    "python3 - <<'PY'\n"
    f"p='{CONF}'\n"
    "block=open('/app/livego-backend-kotlin/nginx/conf/livekit-sfu.conf').read()\n"
    "s=open(p).read()\n"
    "idx=s.rstrip().rfind('}')\n"
    "s=s[:idx]+block+'\\n'+s[idx:]\n"
    "open(p,'w').write(s)\n"
    "PY"
)

run("docker exec app-nginx nginx -t 2>&1")
run("docker exec app-nginx nginx -s reload 2>&1")

c.close()