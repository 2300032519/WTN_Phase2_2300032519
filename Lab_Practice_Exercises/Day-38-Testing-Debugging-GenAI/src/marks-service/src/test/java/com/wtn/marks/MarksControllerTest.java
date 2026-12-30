package com.wtn.marks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarksControllerTest {
    @Mock MarksRepository repository;
    @Mock LookupService lookup;
    @InjectMocks MarksController controller;

    @Test
    void marksAreNotSavedWhenLookupFails() {
        Marks marks = new Marks();
        marks.setStudentId(1L);
        marks.setCourseId(2L);
        doThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE))
                .when(lookup).check(1L, 2L, "Bearer t");

        assertThrows(ResponseStatusException.class, () -> controller.create(marks, "Bearer t"));
        verify(repository, never()).save(any());
    }
}
