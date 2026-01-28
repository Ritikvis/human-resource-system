package com.hrms.DTOS;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class LeaveResponse {
    private Integer leaveId;
    private Integer empId;
    private String empName;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String leaveType;
    private String status;
    private String reason;
}
