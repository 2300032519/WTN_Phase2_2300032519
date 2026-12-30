package com.aroviax.billing.event;

import com.aroviax.common.event.*;
import com.aroviax.common.security.Tokens;
import com.aroviax.common.web.*;
import static com.aroviax.common.web.Errors.fail;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.aroviax.billing.entity.*;
import com.aroviax.billing.repository.*;

@Component
public class BillingEvents implements EventHandler {
    private final InvoiceRepository invoices;
    private final Events events;
    public BillingEvents(InvoiceRepository invoices, @org.springframework.context.annotation.Lazy Events events) {
        this.invoices = invoices; this.events = events;
    }
    @Override public void handle(Event e) {
        if (!"AppointmentCompleted".equals(e.type())) return;
        var appointmentId = Long.valueOf(e.data().get("appointmentId"));
        if (invoices.existsByAppointmentId(appointmentId)) return;
        var i = new Invoice();
        i.appointmentId = appointmentId; i.patientId = e.userId(); i.doctorName = e.data().get("doctorName");
        i.amount = Integer.parseInt(e.data().get("fee"));
        invoices.save(i);
        events.publish("InvoiceGenerated", i.patientId, "A new invoice is ready", Map.of());
    }
}
