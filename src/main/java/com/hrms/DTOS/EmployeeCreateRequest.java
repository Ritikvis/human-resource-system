package com.hrms.DTOS;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class EmployeeCreateRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String mobile;

    private Integer designationId;

    private String departmentCode;
    private Integer companyId;
    private String role; // ADMIN, HR, EMPLOYEE
    private String gender;
    private String password;

    // Professional Details
    private String qualification;
    private String experience;
    private LocalDate joiningDate;
    private String employmentStatus;

    // Bank Details
     private List<BankDetailsRequest> bankDetails;

    // Salary Details
    private BigDecimal basicSalary;
    private BigDecimal houseRentAllowance;
    private BigDecimal medicalAllowance;
    private BigDecimal otherAllowances;

    // Address Details
    private List<AddressRequest> addresses;
}
