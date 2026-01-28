package com.hrms.DTOS;

import lombok.Data;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmployeeProfileUpdateRequest {
    private String firstName;
    private String lastName;
    private String mobile;
    private String gender;
    private Integer designationId;


    private List<BankDetailsRequest> bankDetails;

    // Professional Details
    private String qualification;
    private String experience;
    private LocalDate joiningDate;
    private String employmentStatus;

    // Salary Details
    private BigDecimal basicSalary;
    private BigDecimal houseRentAllowance;
    private BigDecimal medicalAllowance;
    private BigDecimal otherAllowances;

    private List<AddressRequest> addresses;
}
