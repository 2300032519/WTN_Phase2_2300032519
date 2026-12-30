# Day 34 - Backend Microservices Development

## Services
| Service | Port | Database | Path |
|---|---|---|---|
| student-service | 8084 | student_db | /students |
| course-service | 8085 | course_db | /courses |
| marks-service | 8086 | marks_db | /marks |

## Run (Java 17+, Maven, MySQL)
Set `DB_PASSWORD` if your MySQL password is not `root`. In three terminals:

    cd src/student-service   # then course-service, marks-service
    mvn spring-boot:run

Databases and tables are created automatically.

## Test with Postman
Import `src/postman_collection.json`. In each folder run Create, List, Get by id, Update,
then Delete. Delete removes record 1, so run it last.
Also try an empty body (400), an unknown id (404) and the same Create twice (409).

## Screenshots
Add the three running terminals, Postman responses and the MySQL tables.
