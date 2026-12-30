package com.wtn.student;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {
    @Mock StudentRepository repository;
    @Mock StudentEvents events;
    @InjectMocks StudentController controller;

    @Test
    void createSavesAndPublishes() {
        Student student = new Student();
        when(repository.save(student)).thenReturn(student);

        assertSame(student, controller.create(student));
        verify(events).registered(student);
    }

    @Test
    void unknownIdGives404() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> controller.one(9L));
        assertEquals(404, e.getStatusCode().value());
    }
}
