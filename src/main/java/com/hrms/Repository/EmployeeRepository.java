package com.hrms.Repository;

import com.hrms.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);

    boolean existsByEmailAndEmpIdNot(String email, Integer id);

    boolean existsByMobileAndEmpIdNot(String mobile, Integer id);

    java.util.Optional<Employee> findByEmail(String email);

    java.util.Optional<Employee> findByEmpCode(String empCode);

    java.util.Optional<Employee> findByPasswordResetToken(String token);
}
