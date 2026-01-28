package com.hrms.Service;

import com.hrms.DTOS.LeaveRequest;
import com.hrms.DTOS.LeaveResponse;
import com.hrms.Entity.Employee;
import com.hrms.Entity.Leave;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.EmployeeRepository;
import com.hrms.Repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaveService {

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    public LeaveResponse applyForLeave(String email, LeaveRequest req) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        if (req.getFromDate().isAfter(req.getToDate())) {
            throw new BadReqException("From-Date cannot be after To-Date");
        }

        Leave leave = Leave.builder()
                .employee(employee)
                .fromDate(req.getFromDate())
                .toDate(req.getToDate())
                .leaveType(req.getLeaveType())
                .status("PENDING")
                .build();

        Leave saved = leaveRepository.save(leave);
        return mapToResponse(saved);
    }

    public List<LeaveResponse> getEmployeeHistory(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        return leaveRepository.findByEmployeeEmpId(employee.getEmpId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getEmployeeHistoryById(Integer empId) {
        if (!employeeRepository.existsById(empId)) {
            throw new BadReqException("Employee not found with ID: " + empId);
        }
        return leaveRepository.findByEmployeeEmpId(empId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<LeaveResponse> getAllPendingRequests() {
        return leaveRepository.findByStatus("PENDING").stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public LeaveResponse updateLeaveStatus(Integer leaveId, String status) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new BadReqException("Leave request not found"));

        if (!status.equalsIgnoreCase("APPROVED") && !status.equalsIgnoreCase("REJECTED")) {
            throw new BadReqException("Invalid status. Use APPROVED or REJECTED");
        }

        leave.setStatus(status.toUpperCase());
        Leave updated = leaveRepository.save(leave);
        return mapToResponse(updated);
    }

    private LeaveResponse mapToResponse(Leave leave) {
        return LeaveResponse.builder()
                .leaveId(leave.getLeaveId())
                .empId(leave.getEmployee().getEmpId())
                .empName(leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName())
                .fromDate(leave.getFromDate())
                .toDate(leave.getToDate())
                .leaveType(leave.getLeaveType())
                .status(leave.getStatus())
                .build();
    }
}
