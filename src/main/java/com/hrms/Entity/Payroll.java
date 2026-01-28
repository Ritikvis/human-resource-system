package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer payrollId;

    private String month; // e.g. "JAN-2026"
    private Integer year;

    private Integer totalWorkingDays; // e.g. 30 (fixed) or calculated
    private Integer presentDays; // Count from Attendance

    private BigDecimal totalSalary; // Base Gross
    private BigDecimal netSalary; // Calculated based on present days

    private String status; // PAID, UNPAID, PROCESSED

    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}
