package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "employee_leave")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Leave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer leaveId;

    private LocalDate fromDate;
    private LocalDate toDate;
    private String leaveType;
    private String status;

    @ManyToOne
    @JoinColumn(name = "emp_id")
    private Employee employee;
}
