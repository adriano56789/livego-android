import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker ps --format '{{.Names}} {{.Image}}' | head -40",
    "docker ps -q | xargs -I{} docker inspect {} --format '{{.Name}} {{.Config.Image}}' 2>/dev/null | grep -i nginx",
    "ss -lntp 2>/dev/null | head -30",
    "docker ps --format '{{.Names}}' | while read n; do echo \"--- $n\"; docker inspect $n --format '{{range $p, $c := .NetworkSettings.Ports}}{{$p}} -> {{range $c}}{{.HostIp}}:{{.HostPort}} {{end}}{{end}}' 2>/dev/null; done | head -60",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:2500])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:300])
c.close()