package com.wtn.student;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/students")
public class StudentController {
    private final StudentRepository repository;
    private final StudentEvents events;

    public StudentController(StudentRepository repository, StudentEvents events) {
        this.repository = repository;
        this.events = events;
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @GetMapping
    public List<Student> all() {
        return repository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY') or #id == principal.claims['studentId']")
    @GetMapping("/{id}")
    public Student one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody Student body) {
        body.setStudentId(null);
        Student saved = repository.save(body);
        events.registered(saved);
        return saved;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @Valid @RequestBody Student body) {
        one(id);
        body.setStudentId(id);
        return repository.save(body);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        repository.delete(one(id));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String duplicate() {
        return "Duplicate or invalid data";
    }
}
