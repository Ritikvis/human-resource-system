package com.hrms.Controller;

import com.hrms.DTOS.EmployeeCreateRequest;
import com.hrms.Entity.Employee;
import com.hrms.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.security.Principal;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // CREATE Employee
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeCreateRequest emp) {
        Employee savedEmployee = employeeService.createEmployee(emp);
        return new ResponseEntity<>(savedEmployee, HttpStatus.CREATED);
    }

    // GET ALL Employees
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    // GET Employee by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Integer id) {
        return employeeService.getEmployeeById(id)
                .map(emp -> ResponseEntity.ok(emp))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // GET Current Employee Profile
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile(Authentication authentication) {
        if (authentication == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not authenticated");

        Employee employee = employeeService.getEmployeeByEmail(authentication.getName()).orElse(null);

        java.util.List<String> roles = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .toList();

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("username", authentication.getName());
        response.put("authorities", roles);
        response.put("employee", employee);

        return ResponseEntity.ok(response);
    }

    // UPDATE Profile (Self Update for Employees)
    @PutMapping("/profile")
    public ResponseEntity<Employee> updateProfile(Principal principal,
            @RequestBody com.hrms.DTOS.EmployeeProfileUpdateRequest req) {
        return ResponseEntity.ok(employeeService.updateProfile(principal.getName(), req));
    }

    // UPDATE Employee (Admin only)
    // @PutMapping("/{id}")
    // @PreAuthorize("hasRole('ADMIN')")
    // public ResponseEntity<Employee> updateEmployee(
    //         @PathVariable Integer id,
    //         @RequestBody EmployeeUpdateRequest req) {

    //     Employee updated = employeeService.updateEmployee(id, req);
    //     return ResponseEntity.ok(updated);
    // }


    // DELETE Employee (Admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Integer id) {
        return employeeService.getEmployeeById(id)
                .map(emp -> {
                    employeeService.deleteEmployee(id);
                    return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
}
