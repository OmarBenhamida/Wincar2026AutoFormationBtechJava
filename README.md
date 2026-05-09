# WinCar Microservices Platform

## 📋 Vue d'ensemble

WinCar est une plateforme de microservices moderne et scalable construite avec **Spring Boot 3.4** et **Spring Cloud 2024.0.1**.

### ✨ Caractéristiques

- ✅ **Découverte de services** avec Eureka
- ✅ **API Gateway** pour le routage unifié
- ✅ **Configuration centralisée** avec Config Server
- ✅ **Monitoring & Métriques** Prometheus
- ✅ **Circuit Breaker** avec Resilience4j
- ✅ **Containerisation** Docker & Docker Compose
- ✅ **Orchestration** Kubernetes ready
- ✅ **CI/CD** GitHub Actions
- ✅ **Scalabilité horizontale**
- ✅ **Haute disponibilité**

## 🏗️ Architecture

```
Internet
   │
   ▼
┌──────────────────┐
│   API Gateway    │  Port 9092
│  (Load Balancer) │
└────┬─────────────┘
     │
     ├─────────────────────┬──────────────────┬─────────────────┐
     │                     │                  │                 │
     ▼                     ▼                  ▼                 ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ Auth Service │  │ SAV Service  │  │ Transverse   │  │ Other Svcs   │
│   (8088)     │  │   (8087)     │  │   (8089)     │  │              │
└──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘
     │                 │                   │                  │
     └─────────────────┴───────────────────┴──────────────────┘
                       │
        ┌──────────────┴──────────────┐
        │                             │
        ▼                             ▼
    ┌─────────┐              ┌────────────┐
    │ Eureka  │              │ Config     │
    │Registry │              │ Server     │
    └─────────┘              └────────────┘
        │
        ▼
    ┌─────────────┐
    │   MariaDB   │
    └─────────────┘
        │
        ▼
    ┌──────────────────┐
    │  Prometheus      │
    │  + Grafana       │
    └──────────────────┘
```

## 🚀 Quick Start

### Démarrage en 3 commandes

```bash
# 1. Clone
git clone <repo-url>
cd backend

# 2. Environment
cp .env.example .env

# 3. Start
docker-compose up -d
```

### Accès aux Services

| Service | Port | URL |
|---------|------|-----|
| API Gateway | 9092 | http://localhost:9092 |
| Eureka Registry | 8761 | http://localhost:8761 |
| Config Server | 8888 | http://localhost:8888 |
| Auth Service | 8088 | http://localhost:8088 |
| SAV Service | 8087 | http://localhost:8087 |
| Transverse Service | 8089 | http://localhost:8089 |
| Prometheus | 9090 | http://localhost:9090 |

## 📁 Structure du Projet

```
backend/
├── .github/
│   └── workflows/
│       └── build.yml              # CI/CD Pipeline
├── k8s/
│   └── dev/
│       ├── namespace-config.yml
│       ├── registry-deployment.yml
│       └── gateway-deployment.yml
├── docs/
│   ├── ARCHITECTURE.md            # Architecture détaillée
│   ├── DEPLOYMENT.md              # Guide de déploiement
│   ├── DEVELOPMENT.md             # Guide développeur
│   └── API.md                     # Documentation API
├── monitoring/
│   └── prometheus.yml
├── scripts/
│   ├── start.sh
│   ├── stop.sh
│   └── deploy.sh
├── docker-compose.yml             # Development
├── docker-compose.test.yml        # Testing
├── Dockerfile.base                # Multi-stage build
├── .env                           # Configuration
├── wincar-registry/
├── wincar-config-server/
├── wincar-gateway/
├── wincar-auth/
├── wincar-sav/
├── wincar-transverse/
└── README.md
```

## 🛠️ Développement Local

### Prérequis

- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- Git

### Setup Initial

```bash
# 1. Clone repository
git clone <url> && cd backend

# 2. Configuration
cp .env.example .env
nano .env  # Adapter si nécessaire

# 3. Build
mvn clean install

# 4. Start services
docker-compose up -d

# 5. Vérifier
curl http://localhost:9092/actuator/health
```

### Développement d'un Service

```bash
# 1. Naviguer au service
cd wincar-sav

# 2. Démarrer en dev (IDE)
# Ou via Maven
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 3. Tests
mvn test
mvn verify
```

## 📊 Monitoring

### Prometheus Queries

```promql
# Uptime des services
up{job="wincar-sav"} == 1

# Response time (p95)
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[5m]))

# Error rate
rate(http_server_requests_seconds_count{status=~"5.."}[5m])

# Memory usage
jvm_memory_used_bytes{area="heap"}
```

### Dashboard Grafana

Voir `docs/MONITORING.md` pour les dashboards et alertes.

## 🚢 Déploiement

### Docker Compose

```bash
# Start
docker-compose up -d

# Stop
docker-compose down

# Logs
docker-compose logs -f wincar-sav

# Rebuild
docker-compose build --no-cache
```

### Kubernetes

```bash
# Deploy
kubectl apply -f k8s/dev/

# Scale
kubectl scale deployment wincar-gateway --replicas=3 -n wincar-dev

# Logs
kubectl logs -f deployment/wincar-gateway -n wincar-dev
```

### GitHub Actions

Automatique sur push à `main` ou `develop`:
1. Build & Test
2. Security Scan
3. Docker Build
4. Deploy (optionnel)

## 🔐 Sécurité

- **JWT Tokens** pour l'authentification
- **CORS** configuré pour les domaines autorisés
- **Secrets** gérés via `.env` et Kubernetes
- **Healthchecks** automatiques
- **Monitoring** continu

## 📝 Configuration

### Variables d'Environnement (`.env`)

```bash
# Database
MARIADB_ROOT_PASSWORD=root
MARIADB_DATABASE=wincar_transverse_db

# Services
EUREKA_PORT=8761
GATEWAY_PORT=9092
AUTH_SERVICE_PORT=8088

# Security
JWT_SECRET=your-secret-key

# Profiles
SPRING_PROFILES_ACTIVE=docker,dev
```

### Profils Spring

- `dev` - Développement local
- `docker` - Exécution Docker
- `prod` - Production

## 📚 Documentation

- [Architecture](docs/ARCHITECTURE.md) - Vue d'ensemble technique
- [Déploiement](docs/DEPLOYMENT.md) - Guides de déploiement
- [Développement](docs/DEVELOPMENT.md) - Guide pour développeurs
- [API](docs/API.md) - Documentation des API

## 🤝 Contributing

1. Fork le projet
2. Créer une branche (`git checkout -b feature/AmazingFeature`)
3. Commit (`git commit -m 'Add AmazingFeature'`)
4. Push (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## 🐛 Support

Pour les issues, consultez:
1. [Troubleshooting](docs/DEPLOYMENT.md#troubleshooting)
2. GitHub Issues
3. Documentation

## 📄 License

Voir [LICENSE](LICENSE)

## 📧 Contact

Pour les questions: [support@wincar.com](mailto:support@wincar.com)

---

**Made with ❤️ by the WinCar Team**
