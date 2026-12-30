# API documentation (gateway: http://localhost:8080)
All calls except login need `Authorization: Bearer <token>`.

| Method and path | Role | Success |
|---|---|---|
| POST /auth/login | public | 200, token and role |
| POST /auth/register | Admin | 201 |
| GET /students | Admin, Faculty | 200 |
| GET /students/{id} | Admin, Faculty, own | 200 |
| POST /students | Admin | 201 |
| PUT, DELETE /students/{id} | Admin | 200, 204 |
| GET /courses, /courses/{id} | logged in | 200 |
| POST /courses, PUT /courses/{id} | Admin | 201, 200 |
| DELETE /courses/{id} | Admin | 204 |
| GET /marks, /marks/{id}, /marks/notifications | Admin, Faculty | 200 |
| GET /marks/student/{id} | Admin, Faculty, own | 200 |
| POST /marks, PUT /marks/{id} | Admin, Faculty | 201, 200 |
| DELETE /marks/{id} | Admin | 204 |

Errors: 400 invalid data, 401 no valid token, 403 wrong role, 404 not found,
409 duplicate, 503 dependent service unavailable.
