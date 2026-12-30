package com.aroviax.appointment.entity;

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

@Entity @Table(name = "appointments", indexes = {@Index(columnList = "patientId"), @Index(columnList = "doctorId")})
public class Appointment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public Long patientId;
    public Long doctorId;
    public String patientName;
    public String doctorName;
    public LocalDateTime slotStart;
    public int fee;
    public String reason;
    public String status = "BOOKED";
}
