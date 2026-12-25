import paramiko, json, time, sys

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"
BASE = "https://livego.lat"


def main():
    c = paramiko.SSHClient()
    c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
    c.connect(HOST, username=USER, password=PASSWORD, timeout=30)

    def sh(cmd):
        i, o, e = c.exec_command(cmd)
        return o.read().decode(errors="replace")

    def curl(args):
        return sh(f"curl -s -m 20 {args}")

    email = f"lktest{int(time.time())}@gmail.com"
    passw = "Test12345!"

    reg = curl(f"-X POST {BASE}/api/auth/register -H 'Content-Type: application/json' "
               f"-d {json.dumps({'email': email, 'password': passw, 'displayName': 'LKTest'})}")
    print("REGISTER:", reg[:200])
    time.sleep(2)
    r = curl(f"-X POST {BASE}/api/auth/login -H 'Content-Type: application/json' "
             f"-d {json.dumps({'email': email, 'password': passw})}")
    print("LOGIN:", r[:200])
    try:
        d = json.loads(r)
    except Exception:
        print("LOGIN NOT JSON"); c.close(); return
    tok = d.get("token") or d.get("accessToken") or d.get("data", {}).get("token")
    print("TOKEN:", bool(tok))
    if not tok:
        c.close(); return

    auth = f"-H 'Authorization: Bearer {tok}' -H 'Content-Type: application/json'"

    # start
    r = curl(f"-X POST {BASE}/api/livekit/live/start {auth} -d "
             f"{json.dumps({'userId': '', 'title': 'Teste', 'category': 'popular'})}")
    print("START:", r[:400])
    try:
        start = json.loads(r)
    except Exception:
        print("START NOT JSON"); c.close(); return
    room = start.get("roomId") or start.get("data", {}).get("roomId")
    print("ROOM:", room)

    # join as another user (register+login second user)
    email2 = f"lktest2{int(time.time())}@gmail.com"
    curl(f"-X POST {BASE}/api/auth/register -H 'Content-Type: application/json' "
         f"-d {json.dumps({'email': email2, 'password': passw, 'displayName': 'LKTest2'})}")
    time.sleep(1)
    r2 = curl(f"-X POST {BASE}/api/auth/login -H 'Content-Type: application/json' "
              f"-d {json.dumps({'email': email2, 'password': passw})}")
    d2 = json.loads(r2)
    tok2 = d2.get("token") or d2.get("accessToken") or d2.get("data", {}).get("token")
    auth2 = f"-H 'Authorization: Bearer {tok2}' -H 'Content-Type: application/json'"
    if room:
        r = curl(f"-X POST {BASE}/api/livekit/live/join {auth2} -d "
                 f"{json.dumps({'roomId': room, 'userId': ''})}")
        print("JOIN:", r[:400])

    # stop (host)
    if room:
        r = curl(f"-X POST {BASE}/api/livekit/live/stop {auth} -d "
                 f"{json.dumps({'roomId': room, 'userId': ''})}")
        print("STOP:", r[:400])

    # rooms list
    r = curl(f"-X GET {BASE}/api/livekit/live/rooms {auth}")
    print("ROOMS:", r[:300])

    c.close()


if __name__ == "__main__":
    main()