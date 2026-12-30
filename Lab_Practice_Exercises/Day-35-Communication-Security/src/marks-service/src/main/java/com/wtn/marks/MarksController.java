package com.wtn.marks;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/marks")
public class MarksController {
    private final MarksRepository repository;
    private final StudentClient students;
    private final CourseClient courses;

    public MarksController(MarksRepository repository, StudentClient students, CourseClient courses) {
        this.repository = repository;
        this.students = students;
        this.courses = courses;
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @GetMapping
    public List<Marks> all() {
        return repository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @GetMapping("/{id}")
    public Marks one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marks not found"));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY') or #studentId == principal.claims['studentId']")
    @GetMapping("/student/{studentId}")
    public List<Marks> byStudent(@PathVariable Long studentId) {
        return repository.findByStudentId(studentId);
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Marks create(@Valid @RequestBody Marks body, @RequestHeader("Authorization") String token) {
        check(body, token);
        body.setMarkId(null);
        return repository.save(body);
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @PutMapping("/{id}")
    public Marks update(@PathVariable Long id, @Valid @RequestBody Marks body,
                        @RequestHeader("Authorization") String token) {
        check(body, token);
        one(id);
        body.setMarkId(id);
        return repository.save(body);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(one(id));
    }

    // Asks the other services whether the student and course exist
    private void check(Marks body, String token) {
        try {
            students.get(body.getStudentId(), token);
            courses.get(body.getCourseId(), token);
        } catch (feign.FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown student or course");
        } catch (feign.FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Student or course service unavailable");
        }
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String duplicate() {
        return "Duplicate or invalid data";
    }
}
