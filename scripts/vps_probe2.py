import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "cat /app/.env 2>&1 | grep -i -E 'livekit|turn|stun'",
    "ls /etc/nginx/conf.d/ 2>&1; ls /etc/nginx/sites-enabled/ 2>&1",
    "grep -rn 'sfu.livego' /etc/nginx/ 2>&1 | head -20",
    "docker ps --format '{{.Names}}' | grep -i -E 'live|turn|coturn'",
    "getent hosts sfu.livego.lat 2>&1",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd)
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace"))
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:500])
c.close()