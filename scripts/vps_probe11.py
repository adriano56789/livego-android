import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in [
    "ls -la /etc/letsencrypt/live/sfu.livego.lat/ 2>&1",
    "grep -n 'sfu.livego.lat' /app/livego-backend-kotlin/nginx/conf/nginx.conf",
    "docker images livekit/livekit-server --format '{{.Tag}} {{.CreatedAt}}'",
]:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:2000])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:500])
c.close()