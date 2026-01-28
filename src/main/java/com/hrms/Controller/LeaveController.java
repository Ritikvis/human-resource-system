package com.hrms.Controller;

import com.hrms.DTOS.LeaveRequest;
import com.hrms.DTOS.LeaveResponse;
import com.hrms.Service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @PostMapping("/apply")
    public ResponseEntity<LeaveResponse> applyForLeave(Principal principal,
            @RequestBody LeaveRequest req) {
        return ResponseEntity.ok(leaveService.applyForLeave(principal.getName(), req));
    }

    @GetMapping("/history")
    public ResponseEntity<List<LeaveResponse>> getHistory(Principal principal) {
        return ResponseEntity.ok(leaveService.getEmployeeHistory(principal.getName()));
    }

    @GetMapping("/employee/{empId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<List<LeaveResponse>> getEmployeeLeave(@PathVariable Integer empId) {
        return ResponseEntity.ok(leaveService.getEmployeeHistoryById(empId));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<List<LeaveResponse>> getAllPending() {
        return ResponseEntity.ok(leaveService.getAllPendingRequests());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<LeaveResponse> updateStatus(@PathVariable Integer id, @RequestParam String status) {
        return ResponseEntity.ok(leaveService.updateLeaveStatus(id, status));
    }
}
