$uri = "https://inference.dahl.global/v1/status?window=24h"

Write-Host "Verificando status da Dahl API (janela de 24h)..."
try {
    $response = Invoke-RestMethod -Uri $uri -Method Get
    Write-Host "Status obtido com sucesso!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Erro ao consultar status: $_" -ForegroundColor Red
}
