package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer attendanceId;

    private LocalDate attendanceDate;
    private LocalTime checkIn;
    private LocalTime checkOut;

    private String status; // PRESENT, ABSENT, HALF_DAY
    private String workingHours; // e.g. "8h 30m"
    private String notes;

    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}