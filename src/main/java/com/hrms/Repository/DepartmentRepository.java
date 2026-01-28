package com.hrms.Repository;

import com.hrms.Entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    boolean existsByDeptCode(String deptCode);
    Optional<Department> findByDeptCode(String deptCode);
}
