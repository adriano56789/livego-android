import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

cmds = [
    "docker exec app-nginx sh -c 'ls -la /etc/nginx/; ls -la /etc/nginx/conf.d/ /etc/nginx/templates/ /etc/nginx/nginx.conf 2>&1' 2>&1",
    "docker inspect app-nginx --format '{{json .Config.Entrypoint}} | {{json .Config.Cmd}} | {{json .Mounts}}' 2>&1",
]

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
for cmd in cmds:
    print("=== ", cmd[:90])
    stdin, stdout, stderr = c.exec_command(cmd)
    print(stdout.read().decode(errors="replace")[:4000])
    err = stderr.read().decode(errors="replace")
    if err.strip():
        print("ERR:", err[:1000])
c.close()