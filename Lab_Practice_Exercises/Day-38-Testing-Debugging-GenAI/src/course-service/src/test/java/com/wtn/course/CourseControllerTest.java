package com.wtn.course;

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
class CourseControllerTest {
    @Mock CourseRepository repository;
    @InjectMocks CourseController controller;

    @Test
    void createIgnoresClientId() {
        Course course = new Course();
        course.setCourseId(50L);
        when(repository.save(course)).thenReturn(course);

        assertNull(controller.create(course).getCourseId());
    }

    @Test
    void deleteUnknownCourseFails() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> controller.delete(9L));
        verify(repository, never()).delete(any(Course.class));
    }
}
