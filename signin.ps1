$uri = "https://inference.dahl.global/v1/auth/signin"
$body = @{
    "impressão digital" = "13537ff0ee802db05bdffb9d23070f24"
} | ConvertTo-Json

Write-Host "Realizando autenticação na Dahl AI..."
try {
    $response = Invoke-RestMethod -Uri $uri -Method Post -ContentType "application/json" -Body $body -SessionVariable session
    Write-Host "Autenticação realizada com sucesso!" -ForegroundColor Green
    $response | fl
} catch {
    Write-Host "Erro na autenticação: $_" -ForegroundColor Red
}
