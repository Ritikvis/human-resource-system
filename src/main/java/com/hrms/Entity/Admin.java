package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "admin")
public class Admin  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer adminId;

    private String firstName;
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;
    
     @Column(unique = true, nullable = false)
    private String mobile;

    private String password;

    private String role; // "ROLE_ADMIN"

    private Boolean isActive;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
