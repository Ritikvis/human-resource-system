package com.hrms.DTOS;

import java.util.List;

import lombok.Data;

@Data
public class EmployeeUpdateRequest {
    private String firstName;
    private String lastName;
    private String mobile;
    private Integer designationId;

    private String departmentCode;
    private String role;

    // Professional Details
    private String qualification;
    private String experience;
    private java.time.LocalDate joiningDate;
    private String employmentStatus;

    // Bank Details
    private List<BankDetailsRequest> bankDetails;

    // Salary Details
    private java.math.BigDecimal basicSalary;
    private java.math.BigDecimal houseRentAllowance;
    private java.math.BigDecimal medicalAllowance;
    private java.math.BigDecimal otherAllowances;

    // Address Details
    private java.util.List<AddressRequest> addresses;
}
