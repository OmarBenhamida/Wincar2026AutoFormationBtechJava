# WinCar Start Script (Windows PowerShell)

Write-Host "================================"
Write-Host "Starting WinCar Microservices"
Write-Host "================================"

# Load .env
if (Test-Path ".env") {
    Get-Content .env | Where-Object { $_ -notmatch "^#" } | ForEach-Object {
        $key, $value = $_.Split("=", 2)
        [System.Environment]::SetEnvironmentVariable($key, $value)
        Write-Host "  - $key loaded"
    }
    Write-Host "✓ Environment loaded"
} else {
    Write-Host "⚠️  No .env file found. Copy .env.example to .env"
    exit 1
}

Write-Host ""
Write-Host "Building Docker images..."
docker-compose build --no-cache

Write-Host ""
Write-Host "Starting services..."
docker-compose up -d

Write-Host ""
Write-Host "Waiting for services..."
Start-Sleep -Seconds 15

Write-Host ""
Write-Host "Service Status:"
Write-Host "================================"
docker-compose ps

Write-Host ""
Write-Host "✓ All services started!"
Write-Host ""
Write-Host "Access points:"
Write-Host "  - Gateway: http://localhost:9092"
Write-Host "  - Registry: http://localhost:8761"
Write-Host "  - Config: http://localhost:8888"
Write-Host "  - Prometheus: http://localhost:9090"
Write-Host "  - Auth: http://localhost:8088"
Write-Host "  - SAV: http://localhost:8087"
Write-Host "  - Transverse: http://localhost:8089"
