package com.aroviax.billing;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.aroviax.billing.entity.Invoice;
import com.aroviax.billing.repository.*;
import com.aroviax.billing.service.PaymentService;
import com.aroviax.common.event.Events;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class PaymentServiceTest {
    InvoiceRepository invoices = mock(InvoiceRepository.class);
    PaymentRepository payments = mock(PaymentRepository.class);
    PaymentService service = new PaymentService(invoices, payments, mock(Events.class));

    @Test void paidInvoiceCannotBePaidAgain() {
        var i = new Invoice(); i.patientId = 5L; i.status = "PAID";
        when(invoices.findById(1L)).thenReturn(Optional.of(i));
        assertThrows(ResponseStatusException.class, () -> service.pay(1L, 5L));
        verifyNoInteractions(payments);
    }
    @Test void anotherPatientCannotPay() {
        var i = new Invoice(); i.patientId = 5L;
        when(invoices.findById(1L)).thenReturn(Optional.of(i));
        assertThrows(ResponseStatusException.class, () -> service.pay(1L, 6L));
    }
}
