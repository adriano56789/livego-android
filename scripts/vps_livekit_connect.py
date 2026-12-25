import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"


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

# LiveKit must be reachable by name from nginx (network livego-backend-kotlin_livego-net).
run("docker network connect livego-backend-kotlin_livego-net app-livekit 2>&1")
run("docker exec app-livekit getent hosts app-livekit 2>&1; docker exec app-nginx getent hosts app-livekit 2>&1")
run("docker exec app-nginx getent hosts backend 2>&1")

c.close()