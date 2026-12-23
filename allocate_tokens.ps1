param(
    [Parameter(Mandatory=$false)]
    [string]$Fingerprint = "13537ff0ee802db05bdffb9d23070f24",

    [Parameter(Mandatory=$false)]
    [int]$Amount = 10000000
)

$baseUrl = "https://inference.dahl.global/v1"

Write-Host "1. Realizando login para obter sessão..." -ForegroundColor Cyan
$signinBody = @{
    "impressão digital" = $Fingerprint
} | ConvertTo-Json

try {
    $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    $signinResponse = Invoke-RestMethod -Uri "$baseUrl/auth/signin" -Method Post -ContentType "application/json" -Body $signinBody -WebSession $session
    Write-Host "Login realizado com sucesso!" -ForegroundColor Green
} catch {
    Write-Host "Erro no login: $_" -ForegroundColor Red
    exit
}

Write-Host "2. Listando chaves de API para encontrar o ID da chave..." -ForegroundColor Cyan
try {
    $keys = Invoke-RestMethod -Uri "$baseUrl/account/keys" -Method Get -WebSession $session
    $keys | fl

    # Tenta encontrar a chave que corresponde à nossa chave API
    $targetKey = $keys | Where-Object { $_.key -eq "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v" -or $_.id -eq "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v" }

    if (-not $targetKey) {
        Write-Host "Chave exata não encontrada na listagem automática. Por favor, informe o 'key_id' numérico da listagem acima." -ForegroundColor Yellow
        $keyIdInput = Read-Host "Digite o key_id (número)"
        $keyId = [int]$keyIdInput
    } else {
        $keyId = $targetKey.id
        Write-Host "Chave encontrada com ID: $keyId" -ForegroundColor Green
    }
} catch {
    Write-Host "Erro ao listar chaves: $_" -ForegroundColor Red
    exit
}

Write-Host "3. Alocando $Amount tokens para a chave ID $keyId..." -ForegroundColor Cyan
$allocateBody = @{
    "key_id" = $keyId
    "amount" = $Amount
} | ConvertTo-Json

try {
    $allocResponse = Invoke-RestMethod -Uri "$baseUrl/account/allocate" -Method Post -ContentType "application/json" -Body $allocateBody -WebSession $session
    Write-Host "Tokens alocados com sucesso!" -ForegroundColor Green
    $allocResponse | fl
} catch {
    Write-Host "Erro ao alocar tokens: $_" -ForegroundColor Red
}
