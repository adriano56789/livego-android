import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker network ls 2>&1 | head -30",
    "docker inspect app-backend --format '{{json .Config.Networks}}' 2>&1",
    "ls /app/livego-backend-kotlin/*.yml /app/livego-backend-kotlin/*.yaml 2>&1",
    "docker exec app-nginx cat /etc/nginx/conf.d/default.conf 2>&1 | head -120",
    "docker exec app-nginx cat /etc/nginx/conf.d/default.conf 2>&1 | grep -n -E 'server_name|location|proxy_pass' | head -80",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:3000])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:300])
c.close()