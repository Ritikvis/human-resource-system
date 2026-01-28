package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "department", uniqueConstraints = {
        @UniqueConstraint(columnNames = "deptCode")
})
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer deptId;

    @Column(nullable = false)
    private String deptName;

    @Column(nullable = false)
    private String deptCode;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;
}
