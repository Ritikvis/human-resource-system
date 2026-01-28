package com.hrms.Repository;

import com.hrms.Entity.ProfessionalDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfessionalDetailRepository extends JpaRepository<ProfessionalDetail, Integer> {
}
