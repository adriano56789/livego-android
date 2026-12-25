import paramiko
import time

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)


def run(cmd, timeout=600, check=False):
    print("$", cmd)
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if out.strip():
        print(out[:4000])
    if err.strip():
        print("ERR:", err[:2000])
    if check and stderr.strip():
        print("!! stderr non-empty for:", cmd[:120])
    return out, err


# 1) Pull/prepare LiveKit (image already present)
run("docker image inspect livekit/livekit-server:latest >/dev/null 2>&1 || docker pull livekit/livekit-server:latest")

# 2) Remove any previous livekit container
run("docker rm -f app-livekit >/dev/null 2>&1")

# 3) Start LiveKit with the existing config secret and TLS off (nginx handles TLS)
#    The shared secret MUST match LIVEKIT_API_SECRET in the backend .env.
run(
    "docker run -d --name app-livekit --restart always "
    "--network app_livego-net "
    "-p 7880:7880 -p 7881:7881 -p 7882:7882 "
    "-e LIVKIT_PORT=7880 "
    "livekit/livekit-server:latest --dev 2>&1 | head -5",
    check=False,
)

c.close()