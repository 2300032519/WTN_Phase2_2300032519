package com.aroviax.doctor.entity;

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

@Entity @Table(name = "doctor_availability", uniqueConstraints = @UniqueConstraint(columnNames = {"doctorId", "day"}))
public class Availability {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public Long doctorId;
    @Enumerated(EnumType.STRING) @Column(name = "day") public DayOfWeek day;
    public LocalTime startTime;
    public LocalTime endTime;
}
