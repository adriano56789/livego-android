$password = ConvertTo-SecureString 'MshrUfZrh09hWr#' -AsPlainText -Force
$credential = New-Object System.Management.Automation.PSCredential ('root', $password)
$session = New-SSHSession -ComputerName 2.25.192.154 -Credential $credential -AcceptKey
Invoke-SSHCommand -SessionId $session.SessionId -Command 'echo Connected'
Remove-SSHSession -SessionId $session.SessionId
