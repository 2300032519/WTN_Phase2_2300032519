# AROVIAX context (27 Dec 2026)
Stack: Java 21, Spring Boot 3.5.0, Spring Cloud 2025.0.0, React 18, Vite 6, MySQL 8, Kafka 3.9.
Layout: backend/common + 7 services, infrastructure/ (Eureka, Gateway, Kafka compose), frontend/aroviax-ui, scripts/. See README.md for routes, endpoints, commands.
Frontend routes: / , /login, /register, /app/{doctors,appointments,records,billing,profile,schedule,manage,consult/:id}

## Verification status
- Frontend production build: PASSED.
- Frontend screens rendered against a stand-in API: PASSED (not the real backend).
- Java: syntax parse only. NOT compiled, unit tests NOT run (Maven Central was unreachable).
- MySQL, Eureka, Gateway, Kafka, end-to-end workflow, PowerShell scripts: NOT run.
- Screenshots: none yet.

## Next action
Run `mvn clean verify` on Windows, fix errors, run scripts/start.ps1, follow the demonstration, capture screenshots.
