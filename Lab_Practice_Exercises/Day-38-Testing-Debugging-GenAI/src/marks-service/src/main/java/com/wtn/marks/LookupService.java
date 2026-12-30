package com.wtn.marks;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Calls the other services through a circuit breaker
@Service
public class LookupService {
    private static final Logger log = LoggerFactory.getLogger(LookupService.class);
    private final StudentClient students;
    private final CourseClient courses;

    public LookupService(StudentClient students, CourseClient courses) {
        this.students = students;
        this.courses = courses;
    }

    @CircuitBreaker(name = "lookup", fallbackMethod = "unavailable")
    public void check(Long studentId, Long courseId, String token) {
        students.get(studentId, token);
        courses.get(courseId, token);
    }

    private void unavailable(Long studentId, Long courseId, String token, Throwable cause) {
        if (cause instanceof FeignException.NotFound) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown student or course");
        }
        log.warn("Fallback used: {}", cause.getClass().getSimpleName());
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Student or course service unavailable");
    }
}
