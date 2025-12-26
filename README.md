# Demo DDD Event Driven (User Service)

Servicio Reactivo (Spring Boot 3.3 / WebFlux) con arquitectura hexagonal (ports & adapters), DDD, autenticación JWT, eventos Kafka y trazabilidad OpenTelemetry.

## Stack principal
- Java 17, Spring Boot 3.3, WebFlux, Spring Security (JWT, reactive)
- R2DBC + H2 en memoria, Flyway para migraciones/seed
- Kafka (productor/consumidor), Reactor
- Observabilidad: Micrometer Tracing + OTel (exportador Zipkin), logs con `traceId`/`spanId`

## Arquitectura (Hexagonal + DDD)
- **Dominio**: entidades (`User`), value objects (`Email`, `UserId`, `UserName`), eventos de dominio, factoría y puertos (`UserServicePort`, `UserRepositoryPort`, `UserEventPublisherPort`).
- **Aplicación**: casos de uso (`UserServiceImpl`) y adaptadores hacia el dominio (mapers reactivos).
- **Infraestructura (adapters)**:
  - Entrada: `AuthController` (login), `UserReactiveController` (REST WebFlux), seguridad JWT.
  - Salida: R2DBC (`persistence/r2dbc/*`), Kafka (`messaging/kafka/*`).
  - Configuración: seguridad, Kafka, Flyway/H2, tracing, seed verifier.
- **Flujo**: los controladores llaman puertos de aplicación → dominio → adaptadores de salida (repositorio/Kafka). La capa dominio no depende de frameworks.

## Configuración
- Puerto API: `8081`
- Base de datos: H2 en memoria `userdb` (se crea al arrancar).
- Seed: Flyway ejecuta `db/migration/V1__init.sql` y crea 2 usuarios (`Alice`, `Bob`). El arranque loguea `Seed check: X users present in DB`.
- Usuarios para login:
  - `tomas` / `changeme123` (ROLE_ADMIN)
  - `viewer` / `viewer123` (ROLE_VIEWER)
- Kafka: topic `user.created` (crear manualmente en local si no usas compose).

Variables relevantes (`application.properties`):
```
spring.kafka.bootstrap-servers=localhost:9092
jwt.secret-key=supersecretkeysupersecretkeysupersecretkey
jwt.expiration=3600000
```

## Cómo levantar
### Opción rápida (solo servicio, dependencia externa de Kafka)
1) Asegura un broker en `localhost:9092` (o exporta `KAFKA_BOOTSTRAP_SERVERS`).
2) Arranca:
```
./mvnw spring-boot:run
```

### Con Docker Compose (servicio + Kafka + Zookeeper)
```
docker-compose up -d
```
Esto levanta `user-service` en `8081`, Kafka en `kafka:9092` (expuesto en `localhost:9092`) y el gateway de ejemplo en `8085`.

## Endpoints principales
- `POST /api/auth/login` → body `{"username":"tomas","password":"changeme123"}` devuelve JWT.
- `GET /api/rx/users` → requiere `Authorization: Bearer <token>`, lista usuarios.
- `POST /api/rx/users` → crea usuario y emite evento a `user.created` (si Kafka disponible).
- Otros: `GET /api/rx/users/{id}`, `GET /api/rx/users/filter?domain=gmail.com`, `GET /actuator/health`.

Ejemplo de uso:
```
TOKEN=$(curl -s -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"tomas","password":"changeme123"}' | jq -r .token)

curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/rx/users
```

## Logs y trazas
- Patrón de log incluye `traceId` y `spanId`; se propaga en Reactor (`spring.reactor.context-propagation=auto`).
- Exportador Zipkin habilitado por Micrometer/OTel (requiere Zipkin accesible si quieres recoger trazas).

## Tests
```
./mvnw test
```
(se necesita Maven wrapper con acceso a escribir en `~/.m2/wrapper`).

## Notas
- Si Kafka no está corriendo o el topic `user.created` no existe, la creación de usuario sigue adelante y deja un warning en log.
- Para ver los topics:
```
docker exec demo4-kafka-1 kafka-topics --bootstrap-server localhost:9092 --list
```
