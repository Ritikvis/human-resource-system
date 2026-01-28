package com.hrms.Controller;

import com.hrms.DTOS.PayrollResponse;
import com.hrms.Service.PayrollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    @Autowired
    private PayrollService payrollService;

    // Admin generates payroll
    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<PayrollResponse> generatePayroll(
            @RequestParam Integer empId,
            @RequestParam String month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(payrollService.generatePayroll(empId, month, year));
    }
    
    @GetMapping("/history/{empId}")
    public ResponseEntity<List<PayrollResponse>> getPayrollHistory(@PathVariable Integer empId) {
        return ResponseEntity.ok(payrollService.getEmployeePayrollHistory(empId));
    }
}
