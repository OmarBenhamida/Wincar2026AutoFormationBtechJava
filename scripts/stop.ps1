# WinCar Stop Script (Windows PowerShell)

Write-Host "================================"
Write-Host "Stopping WinCar Microservices"
Write-Host "================================"
Write-Host ""

docker-compose down --remove-orphans

Write-Host ""
Write-Host "✓ All services stopped"
