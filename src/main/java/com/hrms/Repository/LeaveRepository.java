package com.hrms.Repository;

import com.hrms.Entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Integer> {
    List<Leave> findByEmployeeEmpId(Integer empId);

    List<Leave> findByStatus(String status);
}
