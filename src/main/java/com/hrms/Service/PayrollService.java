package com.hrms.Service;

import com.hrms.DTOS.PayrollResponse;
import com.hrms.Entity.Attendance;
import com.hrms.Entity.Employee;
import com.hrms.Entity.Payroll;
import com.hrms.Entity.SalaryDetail;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.AttendanceRepository;
import com.hrms.Repository.EmployeeRepository;
import com.hrms.Repository.PayrollRepository;
import com.hrms.Repository.SalaryDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PayrollService {

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SalaryDetailRepository salaryDetailRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    public PayrollResponse generatePayroll(Integer empId, String month, Integer year) {
        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        if (payrollRepository.findByEmployeeEmpIdAndMonthAndYear(empId, month, year).isPresent()) {
            throw new BadReqException("Payroll already generated for this month");
        }

        SalaryDetail userSalary = salaryDetailRepository.findAll().stream()
                .filter(sd -> sd.getEmployee().getEmpId().equals(empId))
                .findFirst()
                .orElseThrow(() -> new BadReqException("Salary Details not set for employee"));

        BigDecimal grossSalary = userSalary.getGrossSalary();

        List<Attendance> monthlyAttendance = attendanceRepository.findByEmployeeEmpId(empId).stream()
                .filter(a -> a.getAttendanceDate().getMonth().name().substring(0, 3)
                        .equalsIgnoreCase(month.substring(0, 3)))
                .filter(a -> a.getAttendanceDate().getYear() == year)
                .collect(Collectors.toList());

        int presentDays = monthlyAttendance.size();
        int totalDays = 30;

        BigDecimal perDay = grossSalary.divide(BigDecimal.valueOf(totalDays), 2, RoundingMode.HALF_UP);
        BigDecimal netPay = perDay.multiply(BigDecimal.valueOf(presentDays));

        Payroll payroll = Payroll.builder()
                .employee(employee)
                .month(month)
                .year(year)
                .totalWorkingDays(totalDays)
                .presentDays(presentDays)
                .totalSalary(grossSalary)
                .netSalary(netPay)
                .status("PROCESSED")
                .build();

        Payroll saved = payrollRepository.save(payroll);
        return mapToResponse(saved);
    }

    public List<PayrollResponse> getEmployeePayrollHistory(Integer empId) {
        return payrollRepository.findByEmployeeEmpId(empId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PayrollResponse mapToResponse(Payroll p) {
        return PayrollResponse.builder()
                .payrollId(p.getPayrollId())
                .empId(p.getEmployee().getEmpId())
                .empName(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName())
                .month(p.getMonth())
                .year(p.getYear())
                .totalDays(p.getTotalWorkingDays())
                .presentDays(p.getPresentDays())
                .grossSalary(p.getTotalSalary())
                .netSalary(p.getNetSalary())
                .status(p.getStatus())
                .build();
    }
}
