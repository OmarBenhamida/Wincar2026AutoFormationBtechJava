# WinCar Microservices - Architecture Guide

## Vue d'ensemble

WinCar est une architecture microservices construite sur **Spring Boot 3.4.5** et **Spring Cloud 2024.0.1** avec les composants suivants:

### Services Principaux

#### 1. **Eureka Registry** (Port 8761)
- Service de découverte centralisé
- Maintient un registre de tous les microservices
- Dashboard accessible à `http://localhost:8761`

#### 2. **Config Server** (Port 8888)
- Gestion centralisée de la configuration
- Source: `wincar-configuration/` directory
- Support pour profiles (dev, prod, etc.)

#### 3. **API Gateway** (Port 9092)
- Point d'entrée unique pour tous les clients
- Route-based filtering
- Load balancing automatique via Eureka
- CORS configuré
- JWT authentication support

#### 4. **Auth Service** (Port 8088)
- Gestion de l'authentification
- Génération de JWT tokens
- Base de données: `wincar_auth_db`

#### 5. **SAV Service** (Port 8087)
- Service Après-Vente
- Base de données: `wincar_sav_db`

#### 6. **Transverse Service** (Port 8089)
- Services transversaux partagés
- Base de données: `wincar_transverse_db`

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Client Layer                         │
└────────┬────────────────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────────────────┐
│              API Gateway (9092)                             │
│  - Route Management                                          │
│  - Load Balancing                                            │
│  - CORS & Security                                           │
└────┬────────────┬────────────────┬────────────────────────┘
     │            │                │
     ▼            ▼                ▼
┌─────────┐  ┌─────────┐  ┌──────────────┐
│ Auth    │  │ SAV     │  │ Transverse   │
│Service  │  │Service  │  │ Service      │
│(8088)   │  │(8087)   │  │ (8089)       │
└─────────┘  └─────────┘  └──────────────┘
     │            │                │
     └────────────┴────────────────┘
            │
            ▼
    ┌──────────────────┐
    │   Eureka Registry│
    │     (8761)       │
    └──────────────────┘
            │
            ▼
    ┌──────────────────┐
    │ Config Server    │
    │    (8888)        │
    └──────────────────┘
            │
            ▼
    ┌──────────────────┐
    │    MariaDB       │
    │   (Port 3307)    │
    └──────────────────┘

┌──────────────────────┐
│   Monitoring Stack   │
│   - Prometheus       │
│   - Grafana (opt)    │
│   - ELK (optional)   │
└──────────────────────┘
```

## Stack Technologique

| Composant | Version | Description |
|-----------|---------|-------------|
| Java | 17 | Runtime |
| Spring Boot | 3.4.5 | Framework Web |
| Spring Cloud | 2024.0.1 | Microservices orchestration |
| MariaDB | 11 | Database |
| Eureka | Netflix | Service Discovery |
| Spring Cloud Gateway | 2024.0.1 | API Gateway |
| OpenFeign | Netflix | Service-to-service calls |
| Resilience4j | 2.x | Circuit breaker |
| Actuator | Spring | Metrics & monitoring |
| Prometheus | Latest | Time-series metrics |

## Installation & Démarrage

### Prérequis
- Docker & Docker Compose
- Java 17+ (pour développement local)
- Maven 3.9+

### Démarrage Rapide

```bash
# 1. Cloner et naviguer au répertoire
cd backend

# 2. Créer le fichier .env
cp .env.example .env

# 3. Démarrer tous les services
docker-compose up -d

# 4. Vérifier le statut
docker-compose ps

# 5. Accéder à l'application
# Gateway: http://localhost:9092
# Registry: http://localhost:8761
# Prometheus: http://localhost:9090
```

### Scripts de Gestion

```bash
# Démarrage
./scripts/start.sh

# Arrêt
./scripts/stop.sh

# Logs en temps réel
docker-compose logs -f
```

## Configuration par Profils

### Profils Disponibles
- `dev` - Développement local
- `docker` - Exécution dans Docker
- `prod` - Production

### Sélectionner un Profil

```bash
# Variable d'environnement
export SPRING_PROFILES_ACTIVE=docker,dev

# Ou dans docker-compose.yml
environment:
  SPRING_PROFILES_ACTIVE: docker,dev
```

## Monitoring & Observabilité

### Prometheus
- URL: `http://localhost:9090`
- Configuration: `monitoring/prometheus.yml`
- Scrape interval: 15 secondes
- Métriques exposées par chaque service via `/actuator/prometheus`

### Endpoints Actuator

Chaque service expose les endpoints:
- `/actuator/health` - Health check
- `/actuator/info` - Application info
- `/actuator/metrics` - Métriques
- `/actuator/prometheus` - Format Prometheus

### Exemple: Requête Prometheus

```promql
# CPU usage
process_cpu_usage

# Memory usage
jvm_memory_used_bytes

# HTTP requests
http_server_requests_seconds_count
```

## Déploiement Kubernetes

### Déployer en Environnement Dev

```bash
# Créer namespace et ressources
kubectl apply -f k8s/dev/namespace-config.yml
kubectl apply -f k8s/dev/registry-deployment.yml
kubectl apply -f k8s/dev/gateway-deployment.yml

# Vérifier le déploiement
kubectl get pods -n wincar-dev
kubectl get services -n wincar-dev

# Port forwarding
kubectl port-forward svc/wincar-gateway 9092:9092 -n wincar-dev
```

## CI/CD

### GitHub Actions Pipeline

Automatisation:
- Build sur chaque commit
- Tests unitaires
- Tests d'intégration
- Scan de sécurité (Trivy)
- SonarQube analysis
- Build d'images Docker

Configuration: `.github/workflows/build.yml`

## Sécurité

### JWT Tokens
- Génération par Auth Service
- Validation par Gateway
- Secret configuré en `.env`

### CORS
- Configuré dans Gateway
- Allowed origins: `localhost:3000`, `localhost:8080`
- Modifiable dans `application-docker.yml`

### Secrets Management
- Variables sensibles dans `.env`
- Docker secrets pour prod
- Kubernetes Secrets en K8s

## Troubleshooting

### Services ne démarrent pas

```bash
# Vérifier les logs
docker-compose logs wincar-sav

# Vérifier la connectivité
docker network ls
docker network inspect wincar-network

# Redémarrer
docker-compose restart wincar-sav
```

### Eureka affiche services unhealthy

- Vérifier la configuration Eureka dans les services
- Vérifier les healthchecks: `/actuator/health`
- Vérifier la connectivité réseau

### Database connection errors

```bash
# Vérifier MariaDB
docker-compose logs mariadb

# Vérifier les credentials dans .env
docker exec wincar-mariadb mysql -u root -proot -e "SHOW DATABASES;"
```

## Documentation Supplémentaire

- [API Documentation](./API.md)
- [Deployment Guide](./DEPLOYMENT.md)
- [Development Guide](./DEVELOPMENT.md)
- [Contributing](./CONTRIBUTING.md)
