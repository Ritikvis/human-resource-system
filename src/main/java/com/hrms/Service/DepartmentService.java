package com.hrms.Service;

import com.hrms.Entity.Company;
import com.hrms.Entity.Department;
import com.hrms.Repository.CompanyRepository;
import com.hrms.Repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public Department createDepartment(Department dept, Integer companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        dept.setCompany(company);

        String prefix = dept.getDeptName().substring(0, Math.min(3, dept.getDeptName().length())).toUpperCase();
        String deptCode;
        do {
            int randomNum = 100 + new Random().nextInt(900);
            deptCode = prefix + randomNum;
        } while (departmentRepository.existsByDeptCode(deptCode));

        dept.setDeptCode(deptCode);
        return departmentRepository.save(dept);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Optional<Department> getDepartmentById(Integer id) {
        return departmentRepository.findById(id);
    }

    public Department updateDepartment(Integer id, Department dept) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        existing.setDeptName(dept.getDeptName());
        existing.setDeptCode(dept.getDeptCode());
        return departmentRepository.save(existing);
    }

    public void deleteDepartment(Integer id) {
        departmentRepository.deleteById(id);
    }
}
