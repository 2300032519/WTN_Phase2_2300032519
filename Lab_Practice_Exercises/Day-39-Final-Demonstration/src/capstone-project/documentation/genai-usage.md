# GenAI usage (Claude)
Claude generated the code and these notes. Check them before presenting.

## Code explanation
The gateway routes a request to a service found through Eureka. The service verifies the
JWT and role, then uses its repository. marks-service checks the student and course
through a circuit breaker before saving.

## Debugging suggestions
- 401: log in again; check that all services use the same JWT_SECRET.
- 403: the role is not allowed for that endpoint.
- 503 from the gateway: the service is not registered in Eureka yet.
- Frontend status 0, 500 or 504: check the gateway and `proxy.conf.json`.

## Debugging example from development
Number fields in the capstone table form were sent as text, because the input `type` was
bound dynamically. A frontend test caught it. The fix uses a fixed `type="number"` input.

## Test case generation
JUnit and Mockito tests in each service, and `forms.spec.ts` in the frontend.

## Code review findings (not yet fixed)
- Demo passwords and a default JWT secret are in the code: replace them outside practice.
- A Kafka outage loses the registration event: an outbox table would prevent that.
- Deleting a student can leave marks and notifications behind in marks_db.
- Registration creates the student and login separately, so one can succeed alone.
