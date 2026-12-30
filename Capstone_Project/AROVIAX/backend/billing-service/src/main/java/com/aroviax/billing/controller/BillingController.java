package com.aroviax.billing.controller;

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
import com.aroviax.billing.service.PaymentService;

@RestController @RequestMapping("/api/billing")
public class BillingController {
    private final InvoiceRepository invoices;
    private final PaymentService payments;
    public BillingController(InvoiceRepository invoices, PaymentService payments) { this.invoices = invoices; this.payments = payments; }

    @GetMapping("/invoices") @PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
    List<Invoice> list(@AuthenticationPrincipal Jwt jwt) {
        return Tokens.is(jwt, "ADMIN") ? invoices.findAll() : invoices.findByPatientIdOrderByCreatedAtDesc(Tokens.id(jwt));
    }
    @PostMapping("/invoices/{id}/pay") @PreAuthorize("hasRole('PATIENT')")
    Invoice pay(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return payments.pay(id, Tokens.id(jwt)); }
}
