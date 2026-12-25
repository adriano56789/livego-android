import paramiko
import json
import re

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"
BASE = "https://livego.lat"

EMAIL = "tkit2@gmail.com"
PASS = "Pass12345!"


def run(c, cmd):
    stdin, stdout, stderr = c.exec_command(cmd)
    return stdout.read().decode(errors="replace"), stderr.read().decode(errors="replace")


def curl(c, args):
    out, err = run(c, f"curl -s -m 15 {args}")
    # split trailing HTTP code
    if "\\nHTTP:" in out:
        body, code = out.rsplit("\\nHTTP:", 1)
        return body, code
    return out, ""


c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=30)

# 1) Login and grab token
body, code = curl(c, f"-X POST {BASE}/api/auth/login -H 'Content-Type: application/json' "
                    f"-d '{json.dumps({'email': EMAIL, 'password': PASS})}'")
print("LOGIN HTTP:", code)
data = json.loads(body)
token = data.get("token") or data.get("accessToken") or data.get("data", {}).get("token")
if not token:
    # maybe nested
    for k in ("data", "user", "result"):
        if isinstance(data.get(k), dict):
            t = data[k].get("token") or data[k].get("accessToken")
            if t:
                token = t
                break
print("TOKEN present:", bool(token))
if not token:
    print("KEYS:", list(data.keys())[:20])
    c.close()
    raise SystemExit(1)

AUTH = f"-H 'Authorization: Bearer {token}'"

# 2) Start a live
body, code = curl(c, f"-X POST {BASE}/api/livekit/live/start {AUTH} "
                    f"-H 'Content-Type: application/json' "
                    f"-d '{{\"userId\":\"\",\"title\":\"Teste LiveKit\",\"category\":\"popular\"}}'")
print("START HTTP:", code)
print("START BODY:", body[:600])
try:
    start = json.loads(body)
except Exception:
    start = {}
room = start.get("roomId")
streamId = start.get("streamId")
lk_token = start.get("token")
url = start.get("url")
print("ROOM:", room, "STREAM:", streamId, "HAS_TOKEN:", bool(lk_token), "URL:", url)

# 3) List rooms
body, code = curl(c, f"{BASE}/api/livekit/live/rooms")
print("ROOMS HTTP:", code, "count:", len(json.loads(body).get("rooms", [])) if body else 0)

# 4) Join as viewer (use a second login for a different identity, or same)
body2, code2 = curl(c, f"-X POST {BASE}/api/livekit/live/join {AUTH} "
                      f"-H 'Content-Type: application/json' "
                      f"-d '{{\"roomId\":\"{room}\",\"userId\":\"\"}}'")
print("JOIN HTTP:", code2)
print("JOIN BODY:", body2[:400])

# 5) Stop
body3, code3 = curl(c, f"-X POST {BASE}/api/livekit/live/stop {AUTH} "
                     f"-H 'Content-Type: application/json' -d '{{\"roomId\":\"{room}\"}}'")
print("STOP HTTP:", code3)
print("STOP BODY:", body3[:300])

c.close()