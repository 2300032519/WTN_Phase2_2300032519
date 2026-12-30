package com.aroviax.billing.service;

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

@Service
public class PaymentService {
    private final InvoiceRepository invoices;
    private final PaymentRepository payments;
    private final Events events;
    public PaymentService(InvoiceRepository invoices, PaymentRepository payments, Events events) {
        this.invoices = invoices; this.payments = payments; this.events = events;
    }
    /** Simulated only. The unique invoiceId on payments stops a concurrent second payment. */
    @Transactional
    public Invoice pay(Long id, Long patientId) {
        var i = invoices.findById(id).filter(x -> x.patientId.equals(patientId))
            .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Invoice not found"));
        if (i.status.equals("PAID")) throw fail(HttpStatus.CONFLICT, "Invoice is already paid");
        var p = new Payment(); p.invoiceId = i.id; p.amount = i.amount;
        payments.saveAndFlush(p);
        i.status = "PAID";
        events.publish("PaymentCompleted", patientId, "Simulated payment received for invoice " + i.id, Map.of());
        return invoices.save(i);
    }
}
