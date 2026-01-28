package com.hrms.Controller;

import com.hrms.DTOS.AttendanceRequest;
import com.hrms.DTOS.AttendanceResponse;
import com.hrms.Service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceResponse> clockIn(Principal principal,
            @RequestBody(required = false) AttendanceRequest req) {
        if (req == null)
            req = new AttendanceRequest();
        return ResponseEntity.ok(attendanceService.clockIn(principal.getName(), req));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceResponse> clockOut(Principal principal) {
        return ResponseEntity.ok(attendanceService.clockOut(principal.getName()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<AttendanceResponse>> getHistory(Principal principal) {
        return ResponseEntity.ok(attendanceService.getEmployeeHistory(principal.getName()));
    }

    @GetMapping("/employee/{empId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<List<AttendanceResponse>> getEmployeeAttendance(@PathVariable Integer empId) {
        return ResponseEntity.ok(attendanceService.getEmployeeHistoryById(empId));
    }
}
