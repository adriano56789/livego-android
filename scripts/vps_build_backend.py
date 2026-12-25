import paramiko
import time

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

REMOTE = "/app/livego-backend-kotlin"


def run(cmd, timeout=1200, show=True):
    print("$", cmd[:250])
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if show and out.strip():
        print(out[-2000:])
    if err.strip():
        print("ERR:", err[-1500:])
    return out, err


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=30)

# Build the shadow jar. The project has a wrapper; fall back to system gradle.
run(f"cd {REMOTE} && (./gradlew --offline shadowJar -q 2>&1 || gradle --offline shadowJar -q) 2>&1 | tail -40", timeout=1800)

# Publish the jar and restart the container.
run(f"cp {REMOTE}/build/libs/livego-backend.jar {REMOTE}/dist-jar/livego-backend.jar")
run(f"docker restart app-backend 2>&1 | head -3")
time.sleep(15)
run("docker logs --tail 30 app-backend 2>&1 | grep -i -E 'error|exception|livekit|started' | head -20")
run("docker exec app-backend sh -c 'curl -s -m 5 -o /dev/null -w \"lk:%{http_code}\\n\" http://app-livekit:7880/' 2>&1")

c.close()