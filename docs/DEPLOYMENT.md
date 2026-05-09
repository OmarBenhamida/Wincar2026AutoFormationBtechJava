# WinCar Deployment Guide

## Environnements

### Local Development (Docker Compose)
- Idéal pour le développement local
- Tous les services dans des conteneurs
- MariaDB incluse

### Production (Kubernetes)
- Haute disponibilité
- Auto-scaling
- Monitoring intégré
- Load balancing

## Déploiement Local

### 1. Prérequis

```bash
# Vérifier les versions
docker --version        # Docker 24+
docker-compose --version # 2.20+
java -version          # 17+
```

### 2. Configuration

```bash
# Copier et adapter .env
cp .env.example .env
vim .env  # Modifier les variables
```

### 3. Démarrage

```bash
# Build et démarrage
docker-compose up -d --build

# Vérifier le démarrage (2-3 minutes)
docker-compose ps
docker-compose logs -f
```

### 4. Validation

```bash
# Gateway
curl http://localhost:9092/actuator/health

# Registry
curl http://localhost:8761

# Services
curl http://localhost:8087/actuator/health  # SAV
curl http://localhost:8088/actuator/health  # Auth
curl http://localhost:8089/actuator/health  # Transverse
```

## Déploiement Kubernetes

### 1. Prérequis

```bash
# Installers
kubectl version --client
helm version

# Cluster
kubectl get nodes
kubectl get namespaces
```

### 2. Préparation des images

```bash
# Build images locales
docker-compose build

# Tag images pour registry
docker tag wincar-registry:latest myregistry.azurecr.io/wincar-registry:latest
docker tag wincar-gateway:latest myregistry.azurecr.io/wincar-gateway:latest

# Push vers registry
docker push myregistry.azurecr.io/wincar-registry:latest
docker push myregistry.azurecr.io/wincar-gateway:latest
```

### 3. Déploiement

```bash
# Créer namespace
kubectl create namespace wincar-dev

# Appliquer les configurations
kubectl apply -f k8s/dev/namespace-config.yml
kubectl apply -f k8s/dev/registry-deployment.yml
kubectl apply -f k8s/dev/gateway-deployment.yml

# Vérifier déploiement
kubectl get pods -n wincar-dev
kubectl describe pod <pod-name> -n wincar-dev

# Logs
kubectl logs -f deployment/wincar-gateway -n wincar-dev
```

### 4. Accès

```bash
# Port forwarding
kubectl port-forward svc/wincar-gateway 9092:9092 -n wincar-dev

# Service de type LoadBalancer
kubectl get svc -n wincar-dev
```

## CI/CD Pipeline

### GitHub Actions

Workflow automatisé:
1. **Build & Test** - Compilation et tests unitaires
2. **Security Scan** - Trivy vulnerability scanning
3. **Docker Build** - Construction des images
4. **Integration Tests** - Tests d'intégration
5. **Deploy** - Déploiement optionnel

Configuration: `.github/workflows/build.yml`

### Secrets GitHub Requis

```
DOCKER_REGISTRY_URL: registre d'images
DOCKER_USERNAME: credentials
DOCKER_PASSWORD: credentials
SONAR_HOST_URL: URL de SonarQube
SONAR_TOKEN: token SonarQube
KUBE_CONFIG: Configuration Kubernetes
```

## Scaling

### Horizontal Scaling (Kubernetes)

```bash
# Manual scaling
kubectl scale deployment wincar-sav --replicas=3 -n wincar-dev

# Auto scaling
kubectl apply -f k8s/dev/gateway-hpa.yml
kubectl get hpa -n wincar-dev
```

### Load Balancing

- Gateway: Load balancer (2-5 replicas)
- Services: Répliques selon besoin
- Database: Connection pooling

## Monitoring & Alertes

### Prometheus

```bash
# Accès
http://localhost:9090

# Query exemples
up{job="wincar-sav"}
rate(http_server_requests_seconds_count[5m])
jvm_memory_used_bytes
```

### Grafana (Optionnel)

```bash
# Docker
docker run -d -p 3000:3000 grafana/grafana

# Ajouter source: Prometheus http://prometheus:9090
```

## Rollback

```bash
# Kubernetes
kubectl rollout history deployment/wincar-gateway -n wincar-dev
kubectl rollout undo deployment/wincar-gateway -n wincar-dev

# Docker
docker-compose down
docker-compose up -d
```

## Backup & Recovery

### Database

```bash
# Backup
docker exec wincar-mariadb mysqldump -u root -proot --all-databases > backup.sql

# Restore
docker exec -i wincar-mariadb mysql -u root -proot < backup.sql
```

## Troubleshooting

### Logs Centralisés

```bash
# Docker
docker-compose logs --tail=100 wincar-gateway

# Kubernetes
kubectl logs pod/<name> -n wincar-dev --previous
```

### Health Checks

```bash
# Tous les services
curl http://localhost:9092/actuator/health | jq .

# Service spécifique
kubectl get pods -n wincar-dev -o json | jq '.items[].status.conditions'
```

## Maintenance

### Updates

```bash
# Build et test localement
docker-compose build --no-cache

# Déployer par environnement
kubectl set image deployment/wincar-gateway wincar-gateway=new-image:tag -n wincar-dev
```
