package com.aroviax.billing;

import com.aroviax.billing.event.BillingEvents;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.aroviax.billing.entity.Invoice;
import com.aroviax.billing.repository.InvoiceRepository;
import com.aroviax.common.event.Event;
import com.aroviax.common.event.Events;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BillingEventsTest {

    InvoiceRepository invoices = mock(InvoiceRepository.class);
    Events events = mock(Events.class);
    BillingEvents handler = new BillingEvents(invoices, events);

    @Test
    void completedAppointmentGeneratesInvoice() {
        var event = new Event(
            "event-1", "AppointmentCompleted", 2L, "Consultation completed",
            Map.of("appointmentId", "99", "fee", "300", "doctorName", "Shyam")
        );

        handler.handle(event);

        var captor = org.mockito.ArgumentCaptor.forClass(Invoice.class);
        verify(invoices).save(captor.capture());

        var invoice = captor.getValue();
        assertEquals(99L, invoice.appointmentId);
        assertEquals(2L, invoice.patientId);
        assertEquals("Shyam", invoice.doctorName);
        assertEquals(300, invoice.amount);
        assertEquals("UNPAID", invoice.status);

        verify(events).publish(
            "InvoiceGenerated", 2L, "A new invoice is ready", Map.of()
        );
    }

    @Test
    void duplicateAppointmentDoesNotGenerateAnotherInvoice() {
        when(invoices.existsByAppointmentId(99L)).thenReturn(true);

        var event = new Event(
            "event-2", "AppointmentCompleted", 2L, "Consultation completed",
            Map.of("appointmentId", "99", "fee", "300", "doctorName", "Shyam")
        );

        handler.handle(event);

        verify(invoices).existsByAppointmentId(99L);
        verify(invoices, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void unrelatedEventIsIgnored() {
        var event = new Event(
            "event-3", "AppointmentBooked", 2L, "Appointment booked", Map.of()
        );

        handler.handle(event);

        verifyNoInteractions(invoices, events);
    }
}


