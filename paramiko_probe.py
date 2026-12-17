import paramiko, sys

host = "2.25.192.154"
pw = "MshrUfZrh09hWr#"
commands = sys.argv[1:] or ["hostname; id; pwd; uname -a"]

client = paramiko.SSHClient()
client.set_missing_host_key_policy(paramiko.AutoAddPolicy())
try:
    client.connect(host, username="root", password=pw, timeout=15, allow_agent=False, look_for_keys=False)
except Exception as e:
    print("CONNECT FAILED:", type(e).__name__, e)
    sys.exit(1)

print("CONNECTED OK")

for c in commands:
    print("$", c)
    stdin, stdout, stderr = client.exec_command(c, timeout=60)
    out = stdout.read().decode("utf-8", "replace")
    err = stderr.read().decode("utf-8", "replace")
    rc = stdout.channel.recv_exit_status()
    print("rc:", rc)
    if out: print(out)
    if err: print("STDERR:", err)

client.close()
