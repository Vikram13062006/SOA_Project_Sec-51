# LEARNKNOW

LEARNKNOW is a Spring Cloud microservice backend for programming learning and knowledge management. It is designed for Review 1 demonstrations through Postman and uses Java 21, Spring Boot 3.4.5, Spring Cloud 2024.0.1, Maven, PostgreSQL, JPA, Eureka, and Spring Cloud Gateway.

## Architecture

```mermaid
flowchart LR
  Client[Postman / Client] --> Gateway[API Gateway :1234]
  Gateway --> Eureka[Eureka Server :8761]
  Gateway --> Auth[AUTH-SERVICE :8081]
  Gateway --> Course[COURSE-SERVICE :8082]
  Gateway --> Access[ACCESS-SERVICE :8083]
  Gateway --> Assignment[ASSIGNMENT-SERVICE :8084]
  Gateway --> Usage[USAGE-SERVICE :8085]
  Gateway --> AI[AI-SERVICE :8086]
  Auth --> AuthDB[(learnknow_auth)]
  Course --> CourseDB[(learnknow_course)]
  Access --> AccessDB[(learnknow_access)]
  Assignment --> AssignmentDB[(learnknow_assignment)]
  Usage --> UsageDB[(learnknow_usage)]
  AI --> AIDB[(learnknow_ai)]
```

## Services and Ports

| Service | Port | Responsibility |
|---|---:|---|
| eureka-server | 8761 | Service discovery dashboard and registry |
| api-gateway | 1234 | Single client entry point and load-balanced routes |
| auth-service | 8081 | Registration, BCrypt passwords, login, JWT, user lookup |
| course-service | 8082 | Courses, modules, and learning resources |
| access-service | 8083 | Enrollment and access checks |
| assignment-service | 8084 | Assignments and code submissions |
| usage-service | 8085 | Activity history and progress |
| ai-service | 8086 | Persisted rule-based programming doubt assistant |

## Database Setup

PostgreSQL 17 is supported. Each service uses a separate database:

`learnknow_auth`, `learnknow_course`, `learnknow_access`, `learnknow_assignment`, `learnknow_usage`, and `learnknow_ai`.

Run [database_setup.sql](database_setup.sql) from pgAdmin or `psql` while connected to the PostgreSQL maintenance database. `CREATE DATABASE` statements must be run outside a normal transaction. Configure these environment variables before starting services:

```powershell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-password"
$env:JWT_SECRET="a-long-development-secret-at-least-32-characters"
```

The six service-specific PostgreSQL URLs are configured in their `application.yml` files. Hibernate uses `ddl-auto: update` for development.

## Running

From the project root, build everything:

```powershell
mvn clean package
```

Start Eureka first, then the services in separate terminals:

```powershell
mvn -pl eureka-server spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl course-service spring-boot:run
mvn -pl access-service spring-boot:run
mvn -pl assignment-service spring-boot:run
mvn -pl usage-service spring-boot:run
mvn -pl ai-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Open the Eureka dashboard at `http://localhost:8761`. Client services register using their configured application names and the default registry URL `http://localhost:8761/eureka/`.

## Gateway Routes

The gateway maps `/api/auth/**`, `/api/courses/**`, `/api/access/**`, `/api/assignments/**`, `/api/usage/**`, and `/api/ai/**` to the corresponding Eureka service using `lb://SERVICE-NAME` routes. It uses Spring Cloud LoadBalancer to select a registered service instance. The gateway listens on port `1234` by default; override it with `SERVER_PORT`.

### Demonstrating course-service load balancing

Run the normal `course-service` instance on port `8082`, then start a second copy in another terminal:

```powershell
mvn -pl course-service spring-boot:run "-Dspring-boot.run.arguments=--server.port=8087"
```

Both instances use the same `learnknow_course` database and register independently with Eureka. Confirm that two `COURSE-SERVICE` instances appear at `http://localhost:8761`, then send repeated authenticated requests to `http://localhost:1234/api/courses/instances/current`. The JSON response identifies which course-service port handled each request (`8082` or `8087`). The gateway uses round-robin selection while both instances are healthy. This demonstrates service-instance load balancing; it does not replicate or load-balance the PostgreSQL database.

## JWT Flow

1. `POST /api/auth/register` creates a user with a BCrypt-hashed password.
2. `POST /api/auth/login` validates credentials and returns a JWT containing `userId`, `email`, and `role`.
3. Send `Authorization: Bearer <token>` on protected auth lookups and application requests.
4. JWT secret and expiration are configurable through `JWT_SECRET` and `JWT_EXPIRATION_MS`.

## Main API List

- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/users/{id}`
- `GET/POST/PUT/DELETE /api/courses`, `GET /api/courses/{id}`, `GET /api/courses/instances/current` (load-balancing demo)
- `GET/POST /api/courses/{courseId}/modules`
- `GET/POST /api/courses/modules/{moduleId}/resources`
- `POST /api/access/enroll`, `GET /api/access/user/{userId}`, `GET /api/access/check/{userId}/{courseId}`, `POST /api/access/validate`
- `GET /api/assignments/course/{courseId}`, `GET /api/assignments/{id}`, `POST /api/assignments`, `POST /api/assignments/{assignmentId}/submit`
- `POST /api/usage/activity`, `GET /api/usage/history/{userId}`, `POST /api/usage/progress`, `GET /api/usage/progress/{userId}/{courseId}`
- `POST /api/ai/ask`

Example AI request:

```json
{"userId":1,"question":"What is a Java NullPointerException?"}
```

## Postman Demonstration

Register and log in through `http://localhost:1234/api/auth/...`, copy the returned token, and add it as a Bearer token in the Postman Authorization tab. Create a course, enroll the user, check access, create or view an assignment, submit code, record progress, and ask the AI endpoint. The same paths work directly on service ports for isolated troubleshooting.

## Verification and Limitations

`mvn package -DskipTests` was verified before the PostgreSQL migration; rerun it after configuration changes. PostgreSQL 17 is detected and running on port `5432`. Full API flow requires PostgreSQL credentials and all services running together.

This Review 1 version uses a deterministic local AI assistant rather than a paid provider. Enrollment checks are exposed by access-service and can be composed by clients or a future orchestration layer. Future enhancements include centralized JWT validation at the gateway, inter-service OpenFeign clients for server-side authorization, richer role policies, automated integration tests with Testcontainers, and production secrets/configuration management.
