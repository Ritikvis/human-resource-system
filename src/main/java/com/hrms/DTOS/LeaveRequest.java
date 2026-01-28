package com.hrms.DTOS;

import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveRequest {
    private LocalDate fromDate;
    private LocalDate toDate;
    private String leaveType; // e.g. SICK, CASUAL
    private String reason;
}
