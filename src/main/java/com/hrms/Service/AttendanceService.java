package com.hrms.Service;

import com.hrms.DTOS.AttendanceRequest;
import com.hrms.DTOS.AttendanceResponse;
import com.hrms.Entity.Attendance;
import com.hrms.Entity.Employee;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.AttendanceRepository;
import com.hrms.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public AttendanceResponse clockIn(String email, AttendanceRequest req) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        if (attendanceRepository.findByEmployeeEmpIdAndAttendanceDate(employee.getEmpId(), LocalDate.now())
                .isPresent()) {
            throw new BadReqException("Already clocked in for today");
        }

        Attendance attendance = Attendance.builder()
                .employee(employee)
                .attendanceDate(LocalDate.now())
                .checkIn(LocalTime.now())
                .status("PRESENT")
                .notes(req.getNotes())
                .build();

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    public AttendanceResponse clockOut(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        Attendance attendance = attendanceRepository
                .findByEmployeeEmpIdAndAttendanceDate(employee.getEmpId(), LocalDate.now())
                .orElseThrow(() -> new BadReqException("No active check-in found for today"));

        if (attendance.getCheckOut() != null) {
            throw new BadReqException("Already clocked out for today");
        }

        attendance.setCheckOut(LocalTime.now());

        // Calculate working hours
        Duration duration = Duration.between(attendance.getCheckIn(), attendance.getCheckOut());
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        attendance.setWorkingHours(hours + "h " + minutes + "m");

        Attendance saved = attendanceRepository.save(attendance);
        return mapToResponse(saved);
    }

    public List<AttendanceResponse> getEmployeeHistory(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        return attendanceRepository.findByEmployeeEmpId(employee.getEmpId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AttendanceResponse> getEmployeeHistoryById(Integer empId) {
        if (!employeeRepository.existsById(empId)) {
            throw new BadReqException("Employee not found with ID: " + empId);
        }
        return attendanceRepository.findByEmployeeEmpId(empId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private AttendanceResponse mapToResponse(Attendance att) {
        return AttendanceResponse.builder()
                .attendanceId(att.getAttendanceId())
                .empId(att.getEmployee().getEmpId())
                .empName(att.getEmployee().getFirstName() + " " + att.getEmployee().getLastName())
                .date(att.getAttendanceDate())
                .checkIn(att.getCheckIn())
                .checkOut(att.getCheckOut())
                .status(att.getStatus())
                .workingHours(att.getWorkingHours())
                .notes(att.getNotes())
                .build();
    }
}
