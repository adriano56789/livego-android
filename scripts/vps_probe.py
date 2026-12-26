import paramiko, sys

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker ps --format '{{.Names}} {{.Image}}' 2>&1 | head -40",
    "docker ps -a --format '{{.Names}}' 2>&1 | grep -i livekit",
    "ls -la /app 2>&1 | head -30",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd)
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace"))
    print(stderr.read().decode(errors="replace"))
c.close()