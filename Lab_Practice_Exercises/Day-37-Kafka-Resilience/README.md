# Day 37 - Kafka Integration and Advanced Features

## Start Kafka (port 9092)
    docker run -d --name kafka -p 9092:9092 apache/kafka:3.9.1

Then start the five applications under `src/` as on Day 35: eureka-server first.

## Exercises
1. Producer `StudentEvents`, consumer `StudentEventListener`
2. Event published when a student is created (topic `student-registered`)
3. Consumed by marks-service
4. Notification saved in MySQL; `GET /marks/notifications`
5. Resilience4j circuit breaker in `LookupService`
6. Outage test (below)

## Test
Run the Postman requests in order on a fresh database. Request 13 should show the welcome
notification.

Outage: stop course-service, then send request 7 five times. Expect 503. The marks-service
log shows `Fallback used`, and after repeated failures `CallNotPermittedException`
(circuit open). Start course-service, wait about 30 seconds and send it again: it should
reach the service (201, or 409 if those marks already exist).

## Screenshots
Both Kafka log lines, the notification response, the 503 and the open-circuit log.
