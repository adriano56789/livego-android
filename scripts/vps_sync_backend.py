import paramiko
import time
import os

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

LOCAL = r"C:\livego.backend"
REMOTE = "/app/livego-backend-kotlin"

FILES = [
    "src/main/kotlin/livego/api/API.kt",
    "src/main/kotlin/livego/services/LiveKitLiveService.kt",
    "src/main/kotlin/livego/controllers/api/LiveKitLiveController.kt",
    "src/main/kotlin/livego/routes/LivekitRoutes.kt",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)

sftp = c.open_sftp()

def run(cmd, timeout=900):
    print("$", cmd[:250])
    stdin, stdout, stderr = c.exec_command(cmd)
    out = stdout.read().decode(errors="replace")
    err = stderr.read().decode(errors="replace")
    if out.strip():
        print(out[:1500])
    if err.strip():
        print("ERR:", err[:1200])
    return out, err


for rel in FILES:
    local = LOCAL + "\\" + rel
    remote = f"{REMOTE}/{rel}"
    if not os.path.exists(local):
        print("MISSING LOCAL:", local)
        continue
    os.makedirs(os.path.dirname(remote), exist_ok=True)
    sftp.put(local, remote)
    print("uploaded", rel)

sftp.close()

# Show the diff markers to confirm the files are there
run(f"ls -la {REMOTE}/src/main/kotlin/livego/services/LiveKitLiveService.kt {REMOTE}/src/main/kotlin/livego/controllers/api/LiveKitLiveController.kt")

c.close()