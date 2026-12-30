package com.wtn.marks;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/marks")
public class MarksController {
    private final MarksRepository repository;

    public MarksController(MarksRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Marks> all() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Marks one(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Marks not found"));
    }

    @GetMapping("/student/{studentId}")
    public List<Marks> byStudent(@PathVariable Long studentId) {
        return repository.findByStudentId(studentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Marks create(@Valid @RequestBody Marks body) {
        body.setMarkId(null);
        return repository.save(body);
    }

    @PutMapping("/{id}")
    public Marks update(@PathVariable Long id, @Valid @RequestBody Marks body) {
        one(id);
        body.setMarkId(id);
        return repository.save(body);
    }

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
