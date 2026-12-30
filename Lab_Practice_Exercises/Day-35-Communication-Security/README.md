# Day 35 - Microservices Communication and Security

## Start order (Java 17+, Maven, MySQL)
Run `mvn spring-boot:run` in each folder under `src/`, one terminal each:
eureka-server, student-service, course-service, marks-service, api-gateway.

Eureka: http://localhost:8761. All API calls go through http://localhost:8090.
Set `DB_PASSWORD` if your MySQL password is not `root`.

## What is covered
1. Eureka registration
2. Spring Cloud Gateway routes
3. marks-service calls student-service and course-service (OpenFeign)
4. Spring Security
5. JWT login: `POST /auth/login`
6. Roles: ADMIN, FACULTY, STUDENT (`@PreAuthorize`). Each service checks the token
7. Unauthorized and authorized tests: Postman collection, run in order on a fresh database

Demo logins: admin/admin123, faculty/faculty123. These and the default JWT secret are
for local practice only.

## Screenshots
Eureka dashboard, and the 401, 403 and successful responses.
