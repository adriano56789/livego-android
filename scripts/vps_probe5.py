import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker ps --format '{{.Names}} {{.Image}} {{.Ports}}' | head -30",
    "cat /app/livego-backend-kotlin/docker-compose.vps-kotlin.yml 2>&1 | head -30",
    "ls /app/nginx* /app/*nginx* 2>&1 | head -20",
    "docker inspect app-signaling --format '{{json .Config.Env}}' 2>&1 | head -c 1500",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:2500])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:300])
c.close()