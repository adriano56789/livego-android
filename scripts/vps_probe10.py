import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker images | grep -i livekit | head",
    "free -m | head -3",
    "nproc",
    "ls /etc/letsencrypt/live/ 2>&1",
    "curl -s -m 8 -o /dev/null -w '%{http_code}\\n' https://sfu.livego.lat/ 2>&1",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:1500])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:300])
c.close()