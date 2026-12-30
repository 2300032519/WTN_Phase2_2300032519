# Student Management System: Architecture

## Problem statement
A college needs one system to register students, manage courses and record marks,
with different access for Admin, Faculty and Student.

## System diagram
```mermaid
flowchart LR
  UI[Angular :4200] --> GW[API Gateway :8080]
  GW --> S[student-service :8081]
  GW --> C[course-service :8082]
  GW --> M[marks-service :8083]
  S --> SD[(student_db)]
  C --> CD[(course_db)]
  M --> MD[(marks_db)]
  S -- student-registered --> K[[Kafka]]
  K --> M
  M -- REST + circuit breaker --> S
  M -- REST + circuit breaker --> C
  S -. registers .-> E[Eureka :8761]
  C -. registers .-> E
  M -. registers .-> E
  GW -. looks up .-> E
```

## Frontend modules
| Module | Pages | Roles |
|---|---|---|
| Auth | Login | all |
| Students | Registration, Dashboard | Admin; Faculty can view |
| Courses | Course Management | Admin; others can view |
| Marks | Marks Management | Faculty, Admin; Student sees own |

## Backend microservices
| Service | Responsibility | Database |
|---|---|---|
| student-service | students, users, JWT login | student_db |
| course-service | courses | course_db |
| marks-service | marks, notifications | marks_db |
| api-gateway | routing (each service checks the token) | none |
| eureka-server | discovery | none |

## Database tables
| Table | Columns |
|---|---|
| users | user_id, username, password_hash, role, student_id |
| students | student_id, student_name, department, email |
| courses | course_id, course_code, course_name, credits |
| marks | mark_id, student_id, course_id, score |
| notifications | notification_id, student_id, message, created_at |

## REST API endpoints (through the gateway)
| Method and path | Purpose | Access |
|---|---|---|
| POST /auth/login | get a JWT | public |
| POST /auth/register | create a user | Admin |
| GET /students, GET /students/{id} | read students | Admin, Faculty; Student own |
| POST /students, PUT and DELETE /students/{id} | manage students | Admin |
| GET /courses, GET /courses/{id} | read courses | all logged in |
| POST /courses, PUT and DELETE /courses/{id} | manage courses | Admin |
| GET /marks/student/{studentId} | marks of a student | Admin, Faculty; Student own |
| POST /marks, PUT /marks/{id} | record marks | Faculty, Admin |
| DELETE /marks/{id} | remove marks | Admin |

## Kafka events
| Topic | Producer | Consumer | Payload | Action |
|---|---|---|---|---|
| student-registered | student-service | marks-service | studentId, studentName, email | save a welcome notification |
