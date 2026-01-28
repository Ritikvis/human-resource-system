package com.hrms.Repository;

import com.hrms.Entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Integer> {
    List<Payroll> findByEmployeeEmpId(Integer empId);

    Optional<Payroll> findByEmployeeEmpIdAndMonthAndYear(Integer empId, String month, Integer year);
}
