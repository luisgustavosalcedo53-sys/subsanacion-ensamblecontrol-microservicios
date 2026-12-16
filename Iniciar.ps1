$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
docker compose up -d --build
if ($LASTEXITCODE -ne 0) {throw 'No se pudo iniciar la planta. Revisa Docker Desktop y los puertos 8080 a 8084.'}
foreach ($port in 8080..8084) {
 $ready=$false
 for ($attempt=0; $attempt -lt 60; $attempt++) {
  try { $h=Invoke-RestMethod "http://127.0.0.1:$port/actuator/health"; if ($h.status -eq 'UP') {$ready=$true;break} } catch {}
  Start-Sleep -Seconds 2
 }
 if (-not $ready) {throw "El servicio del puerto $port no respondió. Consulta docker compose logs."}
}
Start-Process 'http://localhost:8080/'
docker compose ps
