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
    private final LookupService lookup;

    public MarksController(MarksRepository repository, LookupService lookup) {
        this.repository = repository;
        this.lookup = lookup;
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
        lookup.check(body.getStudentId(), body.getCourseId(), token);
        body.setMarkId(null);
        return repository.save(body);
    }

    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    @PutMapping("/{id}")
    public Marks update(@PathVariable Long id, @Valid @RequestBody Marks body,
                        @RequestHeader("Authorization") String token) {
        lookup.check(body.getStudentId(), body.getCourseId(), token);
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

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String duplicate() {
        return "Duplicate or invalid data";
    }
}
