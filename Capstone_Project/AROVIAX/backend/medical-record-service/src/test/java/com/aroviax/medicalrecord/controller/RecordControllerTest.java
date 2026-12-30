package com.aroviax.medicalrecord.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.aroviax.common.event.Events;
import com.aroviax.common.security.Tokens;
import com.aroviax.common.web.ApiClient;
import com.aroviax.medicalrecord.entity.MedicalRecord;
import com.aroviax.medicalrecord.repository.RecordRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

class RecordControllerTest {

    RecordRepository records = mock(RecordRepository.class);
    ApiClient api = mock(ApiClient.class);
    Tokens tokens = mock(Tokens.class);
    Events events = mock(Events.class);

    RecordController controller = new RecordController(records, api, tokens, events);

    Jwt doctor = Jwt.withTokenValue("test-token")
        .header("alg", "none")
        .subject("4")
        .claim("role", "DOCTOR")
        .build();

    @Test
    void rejectsAppointmentOwnedByAnotherDoctor() {
        when(api.call(eq(HttpMethod.GET), eq("appointment-service"),
            anyString(), anyString(), eq(RecordController.Visit.class)))
            .thenReturn(new RecordController.Visit(2L, 5L, "Patient", "Doctor", "CHECKED_IN"));

        var request = new RecordController.Consultation(
            99L, "Notes", "Diagnosis", List.of()
        );

        assertThrows(ResponseStatusException.class,
            () -> controller.create(request, doctor));

        verifyNoInteractions(records, events);
    }

    @Test
    void rejectsAppointmentNotCheckedIn() {
        when(api.call(eq(HttpMethod.GET), eq("appointment-service"),
            anyString(), anyString(), eq(RecordController.Visit.class)))
            .thenReturn(new RecordController.Visit(2L, 4L, "Patient", "Doctor", "BOOKED"));

        var request = new RecordController.Consultation(
            99L, "Notes", "Diagnosis", List.of()
        );

        assertThrows(ResponseStatusException.class,
            () -> controller.create(request, doctor));

        verifyNoInteractions(records, events);
    }

    @Test
    void createsRecordAndCompletesCheckedInAppointment() {
        when(api.call(eq(HttpMethod.GET), eq("appointment-service"),
            anyString(), anyString(), eq(RecordController.Visit.class)))
            .thenReturn(new RecordController.Visit(2L, 4L, "Patient", "Doctor", "CHECKED_IN"));

        when(tokens.service()).thenReturn("service-token");

        var request = new RecordController.Consultation(
            99L, "Consultation notes", "Diagnosis",
            List.of(new RecordController.Item("Medicine A", "1 tablet", "After food"))
        );

        var result = controller.create(request, doctor);

        assertEquals(99L, result.appointmentId);
        assertEquals(2L, result.patientId);
        assertEquals(4L, result.doctorId);
        assertEquals("Diagnosis", result.diagnosis);
        assertEquals(1, result.items.size());
        assertEquals("Medicine A", result.items.get(0).medicine);

        verify(records).saveAndFlush(any(MedicalRecord.class));
        verify(events).publish(eq("PrescriptionGenerated"), eq(2L),
            eq("A new prescription is ready"), anyMap());
        verify(api).call(eq(HttpMethod.POST), eq("appointment-service"),
            eq("/api/appointments/99/complete"), eq("service-token"), eq(Void.class));
    }
}
