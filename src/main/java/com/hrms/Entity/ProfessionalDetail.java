package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfessionalDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer professionalId;

    private String qualification;
    private String experience;
    private LocalDate joiningDate;
    private String employmentStatus;

    @OneToOne
    @JoinColumn(name = "emp_id")
    @JsonBackReference
    private Employee employee;
}
