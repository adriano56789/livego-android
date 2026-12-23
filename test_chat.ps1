$apiKey = "dahl_C8t25E7BLchSdNiuapTdALZTzyHCYp31v"
$uri = "https://inference.dahl.global/v1/chat/completions"

$headers = @{
    "Authorization" = "Bearer $apiKey"
    "Content-Type"  = "application/json"
}

$body = @{
    "model"    = "MiniMaxAI/MiniMax-M2.7"
    "messages" = @(
        @{ "role" = "user"; "content" = "Olá!" }
    )
} | ConvertTo-Json -Depth 10

Write-Host "Enviando teste de chat para Dahl API..."
try {
    $response = Invoke-RestMethod -Uri $uri -Method Post -Headers $headers -Body $body
    Write-Host "Resposta recebida com sucesso!" -ForegroundColor Green
    $response | ConvertTo-Json -Depth 10
} catch {
    Write-Host "Erro na requisição: $_" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $errBody = $reader.ReadToEnd()
        Write-Host "Detalhes do erro: $errBody" -ForegroundColor Yellow
    }
}
