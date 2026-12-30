package com.aroviax.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aroviax.appointment.entity.SlotReservation;
import com.aroviax.appointment.repository.SlotRepository;
import java.time.LocalDateTime;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop"})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SlotConcurrencyTest {
    @Autowired SlotRepository slots;

    @Test void onlyOneConcurrentReservationWins() throws Exception {
        var when = LocalDateTime.of(2030, 1, 1, 10, 0);
        var pool = Executors.newFixedThreadPool(8);
        var gate = new CountDownLatch(1);
        var results = IntStream.range(0, 8).mapToObj(n -> pool.submit(() -> {
            gate.await();
            var s = new SlotReservation();
            s.doctorId = 1L; s.slotStart = when; s.appointmentId = (long) n;
            try { slots.saveAndFlush(s); return true; } catch (RuntimeException e) { return false; }
        })).toList();
        gate.countDown();
        int wins = 0;
        for (var r : results) if (r.get(10, TimeUnit.SECONDS)) wins++;
        pool.shutdown();
        assertEquals(1, wins);
    }
}
