package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer companyId;

    @Column(unique = true, nullable = false)
    private String companyName;

    @Column(unique = true)
    private String registrationNumber;

    private String contactEmail;
    private String contactPhone;
    private String address;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
