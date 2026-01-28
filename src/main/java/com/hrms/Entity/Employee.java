package com.hrms.Entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer empId;
    
    @Column(name = "emp_code", nullable = false, unique = true, length = 20)
    private String empCode;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, unique = true, length = 10)
    private String mobile;

    private Boolean isActive;
    @JsonIgnore
    private String otp;
    @JsonIgnore
    private Boolean isOtpVerified;
 
    @ManyToOne
    @JoinColumn(name = "designation_id", nullable = false)
    private Designation designation;

    private String role;
    @JsonIgnore
    private String password;
    private String profileImageUrl;
    private String gender;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "dept_id")
    private Department department;

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;

    @OneToMany(mappedBy = "employee", fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Address> addresses;

    @OneToOne(mappedBy = "employee")
    @JsonManagedReference
    private ProfessionalDetail professionalDetail;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<BankDetails> bankDetailsList = new ArrayList<>();

    @OneToOne(mappedBy = "employee")
    @JsonManagedReference
    private SalaryDetail salaryDetail;

    private String passwordResetToken;
    private LocalDateTime passwordResetTokenExpiration;
}