import paramiko
import time

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

# Keys already configured in /app/livego-backend-kotlin/.env (must match).
API_KEY = "devkey"
API_SECRET = "3349efe2d67e37190cd52da6e3bd8988b2369db613fbde0ae6c9699f55c31af7"


def run(cmd, timeout=900):
    print("$", cmd[:400])
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if out.strip():
        print(out[:2500])
    if err.strip():
        print("ERR:", err[:1500])
    return out, err


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)

# Replace any previous container
run("docker rm -f app-livekit >/dev/null 2>&1")

# LiveKit with CLI flags. nginx terminates TLS on 443 and proxies signaling
# to 7880. WebRTC media goes directly on UDP 7882 (and RTCP 7883).
# TURN: built-in LiveKit TURN on 3478 (no more coturn).
run(
    "docker run -d --name app-livekit --restart always "
    "-e LIVEKIT_KEYS=\"" + API_KEY + ": " + API_SECRET + "\" "
    "--network app_livego-net "
    "-p 7880:7880 -p 7881:7881 "
    "-p 7882:7882/udp -p 7883:7883 "
    "-p 3478:3478/tcp -p 3478:3478/udp "
    "livekit/livekit-server:latest "
    "--udp-port 7882 "
    "--bind 0.0.0.0",
)

time.sleep(8)
run("docker logs --tail 40 app-livekit 2>&1")
run("docker ps --format '{{.Names}} {{.Status}} {{.Ports}}' | grep -i livekit")

c.close()