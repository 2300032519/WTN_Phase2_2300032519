# Demo script (about 10 minutes)
Start everything beforehand and use fresh student and course names.
Show only what runs on your machine. If a part does not run, say so.

| # | Point | Show | Say |
|---|---|---|---|
| 1 | Introduction | login page | "My project is a Student Management System." |
| 2 | Problem | | "A college needs one place for students, courses and marks, with access by role." |
| 3 | Architecture | architecture.md diagram | "Angular calls a gateway, which routes to three services found through Eureka." |
| 4 | Database | schema.sql, MySQL | "Each service owns its database, so marks has no foreign key to students." |
| 5 | Frontend | register a student, add a course and marks | "An Angular app with pages that change by role." |
| 6 | REST APIs | Postman | "GET reads, POST creates, PUT updates, DELETE removes." |
| 7 | Communication | add marks for student 9999 | "Marks asks the other services first, using OpenFeign." |
| 8 | JWT | request without token, then student login | "401 means not logged in. 403 means not allowed." |
| 9 | Kafka | logs, /marks/notifications | "Registration publishes an event; Marks saves a notification." |
| 10 | Circuit breaker | stop course-service, add marks 5 times | "After repeated failures it stops calling and fails fast." |
| 11 | GitHub | repository | "Day-wise practice and the capstone." |
| 12 | Testing | mvn test, ng test, docs | "JUnit, Mockito and frontend form tests." |

## Likely questions
- **Why microservices?** Services can be changed and deployed separately, at the cost of more setup.
- **What is Eureka for?** Services register there, so others find them by name.
- **What is inside a JWT?** Username, role, expiry and a signature. It is signed, not encrypted.
- **Why Kafka and not REST for notifications?** The student service need not wait for the consumer.
- **What are the circuit states?** Closed, open and half-open.
- **What is dependency injection?** The framework creates objects and supplies them to the class.
- **What would you improve?** Outbox for events, secrets outside the code, cleanup of marks on student deletion.
- **Did you use AI?** Answer honestly: see genai-usage.md, then say what you ran, checked and changed.
