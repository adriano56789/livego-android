import sys
import paramiko

HOST = "2.25.192.154"
USER = "root"
PASSWORD = "MshrUfZrh09hWr#"

def run(cmd, attempts=3):
    last = None
    for i in range(attempts):
        try:
            c = paramiko.SSHClient()
            c.set_missing_host_key_policy(paramiko.AutoAddPolicy())
            c.connect(HOST, port=22, username=USER, password=PASSWORD,
                      timeout=20, banner_timeout=20, auth_timeout=20)
            transport = c.get_transport()
            transport.set_keepalive(10)
            stdin, stdout, stderr = c.exec_command(cmd, timeout=120)
            out = stdout.read().decode(errors="replace")
            err = stderr.read().decode(errors="replace")
            rc = stdout.channel.recv_exit_status()
            c.close()
            return rc, out, err
        except Exception as e:
            last = e
            print(f"[try {i+1}] {type(e).__name__}: {e}", file=sys.stderr)
    return -1, "", f"FAILED: {last}"


if __name__ == "__main__":
    cmd = " ".join(sys.argv[1:]) if len(sys.argv) > 1 else "id"
    rc, out, err = run(cmd)
    if out:
        print(out)
    if err:
        print("[stderr]", err, file=sys.stderr)
    sys.exit(0 if rc == 0 else rc)