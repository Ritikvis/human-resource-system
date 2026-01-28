package com.hrms.Repository;

import com.hrms.Entity.SalaryDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SalaryDetailRepository extends JpaRepository<SalaryDetail, Integer> {
    java.util.Optional<SalaryDetail> findByEmployeeEmpId(Integer empId);
}
