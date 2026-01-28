package com.hrms.Service;

import com.hrms.DTOS.AdminRegisterRequest;
import com.hrms.Entity.Admin;
import com.hrms.Entity.Company;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.AdminRepository;
import com.hrms.Repository.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Admin registerAdmin(AdminRegisterRequest req) {
        if (adminRepository.existsByEmail(req.getEmail())) {
            throw new BadReqException("Email already exists");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new BadReqException("Password is required");
        }

        String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";

        if (!req.getPassword().matches(passwordPattern)) {
            throw new BadReqException("Password must be at least 8 characters long, "
                    + "contain uppercase, lowercase, number, and special character");
        }

        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new BadReqException("Company not found"));

        Admin admin = Admin.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .mobile(req.getMobile())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("ADMIN")
                .company(company)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
                
        return adminRepository.save(admin);
    }
}
