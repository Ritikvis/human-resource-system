package com.hrms.Repository;

import com.hrms.Entity.BankDetails;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankDetailsRepository extends JpaRepository<BankDetails, Integer> {
   
    List<BankDetails> findByEmployeeEmpId(Integer empId);

   
    Optional<BankDetails> findByEmployeeEmpIdAndAccountNumber(Integer empId, String accountNumber);
}
