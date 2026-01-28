package com.hrms.Service;

import com.hrms.DTOS.EmployeeCreateRequest;
import com.hrms.DTOS.EmployeeUpdateRequest;
import com.hrms.DTOS.EmployeeProfileUpdateRequest;
import com.hrms.DTOS.AddressRequest;
import com.hrms.DTOS.BankDetailsRequest;
import com.hrms.Entity.*;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;


@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private DesignationRepository designationRepository;
    @Autowired
    private ProfessionalDetailRepository professionalDetailRepository;
    @Autowired
    private BankDetailsRepository bankDetailsRepository;
    @Autowired
    private SalaryDetailRepository salaryDetailRepository;
    @Autowired
    private AddressRepository addressRepository;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Transactional
    public Employee createEmployee(EmployeeCreateRequest req) {

        if (req.getFirstName() == null || req.getFirstName().isBlank())
            throw new BadReqException("First name is required");

        if (req.getLastName() == null || req.getLastName().isBlank())
            throw new BadReqException("Last name is required");

        if (req.getEmail() == null || req.getEmail().isBlank())
            throw new BadReqException("Email is required");

        if (req.getDepartmentCode() == null || req.getDepartmentCode().isBlank())
            throw new BadReqException("Department code is required");

        if (!req.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new BadReqException("Invalid email format");
        }

        if (req.getMobile() == null || !req.getMobile().matches("^[6-9]\\d{9}$")) {
            throw new BadReqException("Invalid mobile number");
        }

        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new BadReqException("Password is required");
        }

        String passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";

        if (!req.getPassword().matches(passwordPattern)) {
            throw new BadReqException("Password must be at least 8 characters long, "
                    + "contain uppercase, lowercase, number, and special character");
        }

        if (employeeRepository.existsByEmail(req.getEmail())) {
            throw new BadReqException("Email already exists");
        }
        if (employeeRepository.existsByMobile(req.getMobile())) {
            throw new BadReqException("Mobile already exists");
        }

        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new BadReqException("Company not found with id " + req.getCompanyId()));

        Department dept = departmentRepository.findByDeptCode(req.getDepartmentCode())
                .orElseThrow(() -> new BadReqException("Department not found with code " + req.getDepartmentCode()));

        if (req.getDesignationId() == null) {
            throw new BadReqException("Designation is required");
        }

        Designation designation = designationRepository.findById(req.getDesignationId().longValue())
                .orElseThrow(() -> new BadReqException(
                        "Designation not found with id " + req.getDesignationId()));


        Employee emp = Employee.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .mobile(req.getMobile())
                .company(company)
                .department(dept)
                .designation(designation)  
                .gender(req.getGender())
                .role(req.getRole())
                .password(req.getPassword() != null ? passwordEncoder.encode(req.getPassword()) : null)
                .empCode("EMP" + (1000 + new Random().nextInt(9000)))
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Employee savedEmployee = employeeRepository.save(emp);

        // Professional Details
        ProfessionalDetail professional = ProfessionalDetail.builder()
                .qualification(req.getQualification())
                .experience(req.getExperience())
                .joiningDate(req.getJoiningDate())
                .employmentStatus(req.getEmploymentStatus())
                .employee(savedEmployee)
                .build();
        professionalDetailRepository.save(professional);

    
        // Bank Details (multiple)
        if (req.getBankDetails() != null && !req.getBankDetails().isEmpty()) {
            List<BankDetails> bankList = new ArrayList<>();
            for (BankDetailsRequest bankReq : req.getBankDetails()) {
                BankDetails bank = BankDetails.builder()
                        .accountNumber(bankReq.getAccountNumber())
                        .ifscCode(bankReq.getIfscCode())
                        .bankName(bankReq.getBankName())
                        .employee(savedEmployee)
                        .build();
                bankDetailsRepository.save(bank);
                bankList.add(bank);
            }
            savedEmployee.setBankDetailsList(bankList);
        }

        // Salary Details
        SalaryDetail salary = SalaryDetail.builder()
                .basicSalary(req.getBasicSalary())
                .houseRentAllowance(req.getHouseRentAllowance())
                .medicalAllowance(req.getMedicalAllowance())
                .otherAllowances(req.getOtherAllowances())
                .employee(savedEmployee)
                .build();
        salaryDetailRepository.save(salary);

        emp.setAddresses(new java.util.ArrayList<>());
        if (req.getAddresses() != null) {
            for (AddressRequest addrReq : req.getAddresses()) {
                Address address = Address.builder()
                        .addressType(addrReq.getAddressType())
                        .street(addrReq.getStreet())
                        .city(addrReq.getCity())
                        .state(addrReq.getState())
                        .pincode(addrReq.getPincode())
                        .country(addrReq.getCountry())
                        .employee(savedEmployee)
                        .build();
                addressRepository.save(address);
                emp.getAddresses().add(address);
            }
        }

        return savedEmployee;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(Integer id) {
        return employeeRepository.findById(id);
    }

    public Employee updateEmployee(Integer id, EmployeeUpdateRequest req) {

        Employee existing = employeeRepository.findById(id)
                .orElseThrow(() -> new BadReqException("Employee not found with id " + id));

        // Mobile validation
        if (req.getMobile() != null &&
                !req.getMobile().matches("^[6-9][0-9]{9}$")) {
            throw new BadReqException("Invalid mobile number");
        }

        if (req.getMobile() != null &&
                employeeRepository.existsByMobileAndEmpIdNot(req.getMobile(), id)) {
            throw new BadReqException("Mobile number already exists");
        }

        // Update only allowed fields
        existing.setFirstName(req.getFirstName());
        existing.setLastName(req.getLastName());
        existing.setMobile(req.getMobile());

        if (req.getDesignationId() != null) {
            Designation designation = designationRepository
                    .findById(req.getDesignationId().longValue())
                    .orElseThrow(() -> new BadReqException("Designation not found"));
            existing.setDesignation(designation);
        }

        if (req.getDepartmentCode() != null) {
            Department dept = departmentRepository.findByDeptCode(req.getDepartmentCode())
                    .orElseThrow(() -> new BadReqException("Department not found"));
            existing.setDepartment(dept);
        }

        existing.setRole(req.getRole());

        // Update Professional Details
        if (req.getQualification() != null) {
            ProfessionalDetail prof = professionalDetailRepository.findById(existing.getEmpId())
                    .orElseGet(() -> ProfessionalDetail.builder().employee(existing).build());
            prof.setQualification(req.getQualification());
            prof.setExperience(req.getExperience());
            prof.setJoiningDate(req.getJoiningDate());
            prof.setEmploymentStatus(req.getEmploymentStatus());
            professionalDetailRepository.save(prof);
            existing.setProfessionalDetail(prof);
        }

        // Update Bank Details (multiple)
        if (req.getBankDetails() != null && !req.getBankDetails().isEmpty()) {
            List<BankDetails> existingBanks = bankDetailsRepository.findByEmployeeEmpId(existing.getEmpId());
            bankDetailsRepository.deleteAll(existingBanks);

            List<BankDetails> newBanks = new ArrayList<>();
            for (BankDetailsRequest bankReq : req.getBankDetails()) {
                BankDetails bank = BankDetails.builder()
                        .accountNumber(bankReq.getAccountNumber())
                        .ifscCode(bankReq.getIfscCode())
                        .bankName(bankReq.getBankName())
                        .employee(existing)
                        .build();
                bankDetailsRepository.save(bank);
                newBanks.add(bank);
            }
            existing.setBankDetailsList(newBanks);
        }


        // Update Salary Details
        if (req.getBasicSalary() != null) {
            SalaryDetail salary = salaryDetailRepository.findByEmployeeEmpId(existing.getEmpId())
                    .orElseGet(() -> SalaryDetail.builder().employee(existing).build());
            salary.setBasicSalary(req.getBasicSalary());
            salary.setHouseRentAllowance(req.getHouseRentAllowance());
            salary.setMedicalAllowance(req.getMedicalAllowance());
            salary.setOtherAllowances(req.getOtherAllowances());

            java.math.BigDecimal gross = java.math.BigDecimal.ZERO;
            if (salary.getBasicSalary() != null)
                gross = gross.add(salary.getBasicSalary());
            if (salary.getHouseRentAllowance() != null)
                gross = gross.add(salary.getHouseRentAllowance());
            if (salary.getMedicalAllowance() != null)
                gross = gross.add(salary.getMedicalAllowance());
            if (salary.getOtherAllowances() != null)
                gross = gross.add(salary.getOtherAllowances());
            salary.setGrossSalary(gross);
            salary.setNetSalary(gross);

            salaryDetailRepository.save(salary);
            existing.setSalaryDetail(salary);
        }

        // Update Address Details
        if (req.getAddresses() != null) {
            List<Address> existingAddresses = addressRepository.findByEmployeeEmpId(existing.getEmpId());
            for (AddressRequest addrReq : req.getAddresses()) {
                Address address = existingAddresses.stream()
                        .filter(a -> a.getAddressType() != null
                                && a.getAddressType().equalsIgnoreCase(addrReq.getAddressType()))
                        .findFirst()
                        .orElse(Address.builder().employee(existing).addressType(addrReq.getAddressType()).build());

                address.setStreet(addrReq.getStreet());
                address.setCity(addrReq.getCity());
                address.setState(addrReq.getState());
                address.setPincode(addrReq.getPincode());
                address.setCountry(addrReq.getCountry());
                addressRepository.save(address);

                if (existing.getAddresses() == null)
                    existing.setAddresses(new java.util.ArrayList<>());
                if (!existing.getAddresses().contains(address))
                    existing.getAddresses().add(address);
            }
        }

        existing.setUpdatedAt(LocalDateTime.now());
        employeeRepository.save(existing);
        return employeeRepository.findById(id).orElse(existing);
    }

    @Transactional
    public Employee updateProfile(String email, EmployeeProfileUpdateRequest req) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new BadReqException("Employee not found"));

        // Update Personal Info
        if (req.getFirstName() != null)
            employee.setFirstName(req.getFirstName());
        if (req.getLastName() != null)
            employee.setLastName(req.getLastName());
        if (req.getGender() != null)
            employee.setGender(req.getGender());

        if (req.getMobile() != null) {
            if (!req.getMobile().matches("^[6-9]\\d{9}$")) {
                throw new BadReqException("Invalid mobile number");
            }
            if (employeeRepository.existsByMobileAndEmpIdNot(req.getMobile(), employee.getEmpId())) {
                throw new BadReqException("Mobile number already in use");
            }
            employee.setMobile(req.getMobile());
        }

        // Update Designations
       if (req.getDesignationId() != null) {
        Designation designation = designationRepository
                .findById(req.getDesignationId().longValue())
                .orElseThrow(() -> new BadReqException("Designation not found"));
            employee.setDesignation(designation);
        }


        // Update Address
        if (req.getAddresses() != null) {
            List<Address> existingAddresses = addressRepository.findByEmployeeEmpId(employee.getEmpId());
            for (AddressRequest addrReq : req.getAddresses()) {
                Address address = existingAddresses.stream()
                        .filter(a -> a.getAddressType() != null
                                && a.getAddressType().equalsIgnoreCase(addrReq.getAddressType()))
                        .findFirst()
                        .orElse(Address.builder().employee(employee).addressType(addrReq.getAddressType()).build());

                address.setStreet(addrReq.getStreet());
                address.setCity(addrReq.getCity());
                address.setState(addrReq.getState());
                address.setPincode(addrReq.getPincode());
                address.setCountry(addrReq.getCountry());
                addressRepository.save(address);

                if (employee.getAddresses() == null)
                    employee.setAddresses(new java.util.ArrayList<>());
                if (!employee.getAddresses().contains(address))
                    employee.getAddresses().add(address);
            }
        }


        // Update Bank Details (multiple)
        if (req.getBankDetails() != null && !req.getBankDetails().isEmpty()) {
            List<BankDetails> existingBanks = bankDetailsRepository.findByEmployeeEmpId(employee.getEmpId());
            bankDetailsRepository.deleteAll(existingBanks);

            List<BankDetails> newBanks = new ArrayList<>();
            for (BankDetailsRequest bankReq : req.getBankDetails()) {
                BankDetails bank = BankDetails.builder()
                        .accountNumber(bankReq.getAccountNumber())
                        .ifscCode(bankReq.getIfscCode())
                        .bankName(bankReq.getBankName())
                        .employee(employee)
                        .build();
                bankDetailsRepository.save(bank);
                newBanks.add(bank);
            }
            employee.setBankDetailsList(newBanks);
        }

        // Update Professional Details
        if (req.getQualification() != null) {
            ProfessionalDetail prof = professionalDetailRepository.findById(employee.getEmpId())
                    .orElseGet(() -> ProfessionalDetail.builder().employee(employee).build());
            prof.setQualification(req.getQualification());
            prof.setExperience(req.getExperience());
            prof.setJoiningDate(req.getJoiningDate());
            prof.setEmploymentStatus(req.getEmploymentStatus());
            professionalDetailRepository.save(prof);
            employee.setProfessionalDetail(prof);
        }

        // Update Salary Details
        if (req.getBasicSalary() != null) {
            SalaryDetail salary = salaryDetailRepository.findByEmployeeEmpId(employee.getEmpId())
                    .orElseGet(() -> SalaryDetail.builder().employee(employee).build());
            salary.setBasicSalary(req.getBasicSalary());
            salary.setHouseRentAllowance(req.getHouseRentAllowance());
            salary.setMedicalAllowance(req.getMedicalAllowance());
            salary.setOtherAllowances(req.getOtherAllowances());

            java.math.BigDecimal gross = java.math.BigDecimal.ZERO;
            if (salary.getBasicSalary() != null)
                gross = gross.add(salary.getBasicSalary());
            if (salary.getHouseRentAllowance() != null)
                gross = gross.add(salary.getHouseRentAllowance());
            if (salary.getMedicalAllowance() != null)
                gross = gross.add(salary.getMedicalAllowance());
            if (salary.getOtherAllowances() != null)
                gross = gross.add(salary.getOtherAllowances());
            salary.setGrossSalary(gross);
            salary.setNetSalary(gross);

            salaryDetailRepository.save(salary);
            employee.setSalaryDetail(salary);
        }

        employee.setUpdatedAt(LocalDateTime.now());
        employeeRepository.save(employee);
        return employeeRepository.findByEmail(email).orElse(employee);
    }

    public Optional<Employee> getEmployeeByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    public void deleteEmployee(Integer id) {
        employeeRepository.deleteById(id);
    }
}
