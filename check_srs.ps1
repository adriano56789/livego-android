$password = ConvertTo-SecureString 'MshrUfZrh09hWr#' -AsPlainText -Force
$credential = New-Object System.Management.Automation.PSCredential ('root', $password)
$session = New-SSHSession -ComputerName 2.25.192.154 -Credential $credential -AcceptKey

# Check SRS config location
Invoke-SSHCommand -SessionId $session.SessionId -Command 'find /etc -name "*srs*" -type f 2>/dev/null'
Invoke-SSHCommand -SessionId $session.SessionId -Command 'find /usr -name "*srs*" -type f 2>/dev/null'
Invoke-SSHCommand -SessionId $session.SessionId -Command 'which srs'
Invoke-SSHCommand -SessionId $session.SessionId -Command 'systemctl status srs 2>&1 || echo "SRS service not found"'
Invoke-SSHCommand -SessionId $session.SessionId -Command 'docker ps | grep srs || echo "No SRS docker container"'

# Check nginx config
Invoke-SSHCommand -SessionId $session.SessionId -Command 'nginx -t 2>&1'
Invoke-SSHCommand -SessionId $session.SessionId -Command 'cat /etc/nginx/sites-enabled/livego.lat 2>/dev/null || cat /etc/nginx/conf.d/livego.lat 2>/dev/null || ls /etc/nginx/sites-enabled/ 2>/dev/null'

Remove-SSHSession -SessionId $session.SessionId
