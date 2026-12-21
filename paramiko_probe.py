import os, paramiko, sys

host = "2.25.192.154"
pw = "MshrUfZrh09hWr#"
commands = sys.argv[1:] or ["hostname; id; pwd; uname -a"]

client = paramiko.SSHClient()
client.load_system_host_keys()
# Never auto-add unknown host keys (MITM risk). Pin the key via VPS_HOST_KEY_B64
# or add it to ~/.ssh/known_hosts (e.g. ssh-keyscan 2.25.192.154).
expected_key = os.environ.get("VPS_HOST_KEY_B64")
if expected_key:
    class PinnedHostKeyPolicy(paramiko.MissingHostKeyPolicy):
        def missing_host_key(self, client, hostname, key):
            if key.get_base64() == expected_key:
                client.get_host_keys().add(hostname, key.get_name(), key)
                return
            raise paramiko.SSHException("Host key mismatch for " + hostname)
    client.set_missing_host_key_policy(PinnedHostKeyPolicy())
else:
    client.set_missing_host_key_policy(paramiko.RejectPolicy())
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
