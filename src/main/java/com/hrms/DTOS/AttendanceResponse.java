package com.hrms.DTOS;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class AttendanceResponse {
    private Integer attendanceId;
    private Integer empId;
    private String empName;
    private LocalDate date;
    private LocalTime checkIn;
    private LocalTime checkOut;
    private String status;
    private String workingHours;
    private String notes;
}
