# WinCar Development Guide

## 📝 Contribution Guidelines

### Nouvelles Features

1. **Créer une branche**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Implémenter la feature**
   - Suivre la structure existante
   - Ajouter des tests
   - Documenter le code

3. **Tester**
   ```bash
   mvn test
   mvn verify
   ```

4. **Commit & Push**
   ```bash
   git add .
   git commit -m "feat: description claire"
   git push origin feature/your-feature-name
   ```

5. **Pull Request**
   - Décrire les changes
   - Référencer les issues
   - Attendre review

### Code Standards

#### Style de Code

```java
// Format: Google Java Style
// Utiliser IDE pour auto-format

// Utiliser lombok pour réduire boilerplate
@Data
@Builder
public class User {
    private Long id;
    private String name;
}

// Logging
@Slf4j
public class UserService {
    public void createUser(User user) {
        log.info("Creating user: {}", user.getName());
        // ...
    }
}
```

#### Structure d'un Service

```
wincar-sav/
├── pom.xml
├── Dockerfile
└── src/
    ├── main/
    │   ├── java/com/benhamida/wincar_sav/
    │   │   ├── WincarSavApplication.java
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── service/
    │   │   ├── repository/
    │   │   ├── entity/
    │   │   ├── dto/
    │   │   ├── exception/
    │   │   └── util/
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-docker.yml
    │       └── application-prod.yml
    └── test/
        └── java/com/benhamida/wincar_sav/
```

#### Nommage

| Type | Convention | Exemple |
|------|-----------|---------|
| Classe | PascalCase | UserService |
| Method | camelCase | getUserById |
| Constant | UPPER_SNAKE_CASE | MAX_USERS |
| Variable | camelCase | userName |
| Package | lowercase.dot | com.benhamida.wincar_sav |

## 🧪 Tests

### Tests Unitaires

```java
@SpringBootTest
class UserServiceTest {
    @Mock
    UserRepository repository;
    
    @InjectMocks
    UserService service;
    
    @Test
    void shouldFindUserById() {
        // Given
        Long userId = 1L;
        User user = new User(userId, "John");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        
        // When
        User result = service.getUserById(userId);
        
        // Then
        assertThat(result).isEqualTo(user);
        verify(repository).findById(userId);
    }
}
```

### Tests d'Intégration

```bash
# Lancer les tests d'intégration
mvn verify

# Avec profil docker
SPRING_PROFILES_ACTIVE=docker mvn verify
```

### Coverage

```bash
# Générer un rapport de couverture
mvn jacoco:report

# Voir le rapport
open target/site/jacoco/index.html
```

## 🔧 Configuration Locale

### Application.yml

```yaml
spring:
  application:
    name: wincar-sav-service
  
  datasource:
    url: jdbc:mariadb://localhost:3307/wincar_sav_db
    username: root
    password: ""
  
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MariaDBDialect

eureka:
  client:
    service-url:
      defaultZone: http://dev:dev@localhost:8761/eureka/

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics

server:
  port: 8087
```

## 🔍 Debugging

### Logs

```java
// Console
@Slf4j
public class UserService {
    public void createUser(User user) {
        log.debug("Debug: {}", user);
        log.info("Info: User created");
        log.warn("Warning: Low memory");
        log.error("Error: {}", ex);
    }
}

// Application.yml
logging:
  level:
    root: INFO
    com.benhamida: DEBUG
  pattern:
    console: "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"
```

### Remote Debugging

```bash
# Start with debug mode
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005 -jar app.jar

# IDE: Run -> Debug Configuration -> Remote
```

### Database Query Logging

```yaml
spring:
  jpa:
    properties:
      hibernate:
        show_sql: true
        use_sql_comments: true
    hibernate:
      format_sql: true

logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## 📦 Dependencies Management

### Ajouter une Dépendance

```bash
# Rechercher
mvn dependency:tree | grep "your-lib"

# Ajouter au pom.xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>library-name</artifactId>
    <version>1.0.0</version>
</dependency>

# Vérifier les conflits
mvn dependency:tree -Dverbose
```

### Version Consistency

Toujours maintenir les versions principales cohérentes:
- Java 17
- Spring Boot 3.4.5
- Spring Cloud 2024.0.1

## 🔄 Workflow CI/CD Locale

### Avant le Commit

```bash
# 1. Tests
mvn test

# 2. Code Quality
mvn clean verify sonar:sonar

# 3. Format Code
mvn spotless:apply

# 4. Build
mvn clean package
```

### Lancer Localement

```bash
# Dans l'IDE
mvn spring-boot:run

# Ou directement
java -jar target/wincar-sav-0.0.1-SNAPSHOT.jar
```

## 🐳 Docker Development

### Build Image Locale

```bash
# Build
docker build -t wincar-sav:dev .

# Run
docker run -it -p 8087:8087 wincar-sav:dev

# Avec environment
docker run -it -p 8087:8087 \\
  -e SPRING_PROFILES_ACTIVE=dev \\
  -e SPRING_DATASOURCE_URL=jdbc:mariadb://host.docker.internal:3307/wincar_sav_db \\
  wincar-sav:dev
```

### Docker Compose Local

```bash
# Development (all services)
docker-compose up -d

# Rebuild after code changes
docker-compose build --no-cache wincar-sav
docker-compose up -d wincar-sav

# Logs
docker-compose logs -f wincar-sav
```

## 📚 Ressources Utiles

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Maven Documentation](https://maven.apache.org/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)

## 🆘 Troubleshooting

### Maven Build Fails

```bash
# Clean cache
mvn clean install -U

# Check dependencies
mvn dependency:tree
```

### Port Already in Use

```bash
# Kill process
# Windows
netstat -ano | findstr :8087
taskkill /PID <PID> /F

# Linux
lsof -i :8087
kill -9 <PID>
```

### Docker Issues

```bash
# Clean docker
docker system prune -a

# Check logs
docker-compose logs --tail=50
```

---

Happy coding! 🚀
