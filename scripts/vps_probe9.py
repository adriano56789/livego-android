import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

c = paramiko.SSHClient()
c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
c.connect(HOST, username=USER, password=PASSWORD, timeout=20)
stdin, stdout, stderr = c.exec_command("sed -n '250,600p' /app/livego-backend-kotlin/nginx/conf/nginx.conf")
print(stdout.read().decode(errors="replace")[:16000])
c.close()