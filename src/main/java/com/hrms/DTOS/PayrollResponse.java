package com.hrms.DTOS;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PayrollResponse {
    private Integer payrollId;
    private Integer empId;
    private String empName;
    private String month;
    private Integer year;
    private Integer totalDays;
    private Integer presentDays;
    private BigDecimal grossSalary;
    private BigDecimal netSalary;
    private String status;
}
