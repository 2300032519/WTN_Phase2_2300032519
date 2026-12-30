# Student Management Capstone
Angular, Spring Boot microservices, MySQL and Kafka.

## Run
1. Start MySQL (set `DB_PASSWORD` if not `root`).
2. `docker run -d --name kafka -p 9092:9092 apache/kafka:3.9.1` (or `docker start kafka`)
3. `mvn spring-boot:run` in eureka-server, then student, course, marks and api-gateway.
4. In `frontend`: `npm install`, then `npx ng serve -o`.

Demo logins (local only): admin/admin123, faculty/faculty123.

## Documentation
`documentation/` (architecture, API, GenAI), `database/schema.sql`, `postman_collection.json`.
