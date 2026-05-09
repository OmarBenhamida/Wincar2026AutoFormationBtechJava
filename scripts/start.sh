#!/bin/bash

# Script to start WinCar microservices using Docker Compose
set -e

echo "================================"
echo "Starting WinCar Microservices"
echo "================================"

# Load environment variables
if [ -f .env ]; then
    export $(cat .env | grep -v "^#" | xargs)
    echo "✓ Environment variables loaded"
fi

# Build all services
echo "Building Docker images..."
docker-compose build --no-cache

# Start services
echo "Starting services..."
docker-compose up -d

# Wait for services to be healthy
echo "Waiting for services to be healthy..."
sleep 10

# Check services status
echo ""
echo "Service Status:"
echo "================================"
docker-compose ps

echo ""
echo "✓ All services started successfully!"
echo ""
echo "Access points:"
echo "  - Gateway: http://localhost:9092"
echo "  - Registry (Eureka): http://localhost:8761"
echo "  - Config Server: http://localhost:8888"
echo "  - Auth Service: http://localhost:8088"
echo "  - SAV Service: http://localhost:8087"
echo "  - Transverse Service: http://localhost:8089"
echo "  - Prometheus: http://localhost:9090"
