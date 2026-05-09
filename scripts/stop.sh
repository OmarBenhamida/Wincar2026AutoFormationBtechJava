#!/bin/bash

# Script to stop WinCar microservices
set -e

echo "================================"
echo "Stopping WinCar Microservices"
echo "================================"

docker-compose down --remove-orphans

echo "✓ All services stopped"
