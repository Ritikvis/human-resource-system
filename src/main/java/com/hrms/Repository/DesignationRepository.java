package com.hrms.Repository;

import com.hrms.Entity.Designation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DesignationRepository extends JpaRepository<Designation, Long> {
    boolean existsByDesignation(String designation);

    List<Designation> findByDesignationContainingIgnoreCase(String search);
}
