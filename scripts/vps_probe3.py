import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker exec app-nginx ls /etc/nginx/conf.d/ 2>&1",
    "docker exec app-nginx cat /etc/nginx/conf.d/*.conf 2>&1 | grep -n -E 'server_name|proxy_pass|livekit|sfu' | head -60",
    "cat /app/livego-backend-kotlin/.env 2>&1 | grep -i -E 'livekit|turn|stun|jwt' | head -30",
    "ls /app/backend/.env 2>&1 && grep -i -E 'livekit|turn|stun' /app/backend/.env 2>&1 | head",
    "docker inspect app-nginx --format '{{json .Config.Env}}' 2>&1 | tr ',' '\\n' | grep -i -E 'livekit|turn|stun' | head",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:80])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:2000])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:300])
c.close()