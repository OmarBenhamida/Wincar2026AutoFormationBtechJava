# WinCar Troubleshooting Guide

## 🔴 Common Issues & Solutions

### 1. Services Don''t Start

**Symptom:** `docker-compose up` fails or services exit immediately

**Solutions:**

```bash
# Check logs
docker-compose logs wincar-sav

# Verify ports are free
netstat -ano | findstr :8087

# Clean restart
docker-compose down -v
docker-compose up --build

# Check memory
docker stats
```

### 2. Database Connection Errors

**Symptom:** `Connection refused` or `Access denied`

**Solutions:**

```bash
# Test MariaDB
docker exec wincar-mariadb mysql -u root -proot -e "SHOW DATABASES;"

# Check environment variables
docker-compose config | grep -A 5 "mariadb:"

# Verify credentials in .env
grep MARIADB .env
```

### 3. Eureka Shows Unhealthy Services

**Symptom:** Services registered but marked as DOWN in Eureka dashboard

**Solutions:**

```bash
# Check service logs
docker logs wincar-sav

# Verify Eureka URL
curl http://localhost:8761

# Check service health
curl http://localhost:8087/actuator/health | jq .

# Restart service
docker-compose restart wincar-sav
```

### 4. Gateway Routes Not Working

**Symptom:** 404 or 503 errors when accessing through gateway

**Solutions:**

```bash
# Verify services are registered
curl http://localhost:8761/eureka/apps | jq .

# Check gateway routes
curl http://localhost:9092/actuator/gateway/routes

# Test direct access
curl http://localhost:8087/api/endpoint

# Check logs
docker logs wincar-gateway
```

### 5. Port Already in Use

**Symptom:** `Address already in use` error

**Solutions:**

```bash
# Windows - Find and kill process
netstat -ano | findstr :9092
taskkill /PID 1234 /F

# Or change port in docker-compose.yml or .env
ports:
  - "9093:9092"  # Use different external port

# Restart Docker service
docker-compose down
docker system prune
docker-compose up -d
```

### 6. Out of Memory

**Symptom:** Containers killed or services crash

**Solutions:**

```bash
# Check Docker resources
docker stats

# Reduce JVM memory
# In Dockerfile or docker-compose.yml
JAVA_OPTS: "-Xmx256m -Xms128m"

# Or increase Docker memory limit
# Docker Desktop: Preferences > Resources > Memory
```

### 7. Database Data Lost After Restart

**Symptom:** Database reset when containers restart

**Solutions:**

```bash
# Use named volumes (docker-compose.yml)
volumes:
  - mariadb_data:/var/lib/mysql

# Or mount host directory
volumes:
  - ./data/mysql:/var/lib/mysql

# Backup database
docker exec wincar-mariadb mysqldump -u root -proot --all-databases > backup.sql

# Restore database
docker exec -i wincar-mariadb mysql -u root -proot < backup.sql
```

### 8. Kubernetes Pod Crashes

**Symptom:** Pod restarts continuously

**Solutions:**

```bash
# Check pod events
kubectl describe pod <pod-name> -n wincar-dev

# View logs
kubectl logs <pod-name> -n wincar-dev

# View previous logs (if crashed)
kubectl logs <pod-name> -n wincar-dev --previous

# Debug shell
kubectl exec -it <pod-name> -n wincar-dev -- sh

# Check resource requests
kubectl get resourcequota -n wincar-dev
```

### 9. Prometheus Not Scraping Metrics

**Symptom:** No data in Prometheus or Grafana

**Solutions:**

```bash
# Verify endpoints are accessible
curl http://localhost:8087/actuator/prometheus

# Check Prometheus config
cat monitoring/prometheus.yml

# Verify service names match
# Docker: use container names (wincar-sav)
# Kubernetes: use service names (wincar-sav-service)

# Restart Prometheus
docker-compose restart prometheus
```

### 10. Network Issues in Docker

**Symptom:** Services can''t communicate

**Solutions:**

```bash
# Verify network exists
docker network ls | grep wincar

# Check network configuration
docker network inspect wincar-network

# Test connectivity between containers
docker exec wincar-gateway curl http://wincar-registry:8761

# Force network recreate
docker-compose down -v
docker network prune
docker-compose up -d
```

## 📊 Performance Issues

### Slow Response Times

```bash
# Check resource usage
docker stats

# Monitor JVM
curl http://localhost:8087/actuator/metrics | jq .

# Check database queries
# In mariadb
docker exec -it wincar-mariadb mysql -u root -proot
> SET SESSION general_log = ON;
> SELECT * FROM mysql.general_log\G

# Enable query logging in Spring
logging:
  level:
    org.hibernate.SQL: DEBUG
```

### High Memory Usage

```bash
# Reduce heap size
JAVA_OPTS: "-Xmx512m -Xms256m"

# Check for memory leaks
curl http://localhost:8087/actuator/heapdump

# Analyze with jhat
jhat heapdump
```

## 🔍 Monitoring & Debugging

### Check All Service Health

```bash
#!/bin/bash
services=("8761" "8888" "9092" "8088" "8087" "8089")

for port in "${services[@]}"; do
    echo "Checking port $port..."
    curl -s http://localhost:$port/actuator/health | jq .
done
```

### Generate Debug Report

```bash
# Collect all logs
docker-compose logs > logs.txt

# System info
docker version >> logs.txt
docker-compose version >> logs.txt

# Configuration
docker-compose config >> logs.txt

# Share for support
# Keep sensitive data out!
```

## 🚀 Recovery Steps

### Complete Reset

```bash
# 1. Stop everything
docker-compose down -v

# 2. Remove images (optional)
docker-compose down --rmi all

# 3. Clean system
docker system prune -a

# 4. Rebuild from scratch
docker-compose build --no-cache

# 5. Start fresh
docker-compose up -d

# 6. Verify
docker-compose ps
```

### Database Recovery

```bash
# 1. Backup current state (if needed)
docker exec wincar-mariadb mysqldump -u root -proot > backup.sql

# 2. Reset database
docker exec wincar-mariadb mysql -u root -proot -e "DROP DATABASE wincar_sav_db; CREATE DATABASE wincar_sav_db;"

# 3. Restart application
docker-compose restart wincar-sav

# 4. Application recreates schema (if ddl-auto: update)
```

---

**Still having issues?** Check logs first:
```bash
docker-compose logs -f [service-name]
```
