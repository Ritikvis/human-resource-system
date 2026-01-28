package com.hrms.Security;

import com.hrms.Entity.Admin;
import com.hrms.Entity.Employee;
import com.hrms.Repository.AdminRepository;
import com.hrms.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AdminRepository adminRepository;

        @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

            Optional<Employee> empOpt = employeeRepository.findByEmail(username)
                    .or(() -> employeeRepository.findByEmpCode(username));

            if (empOpt.isPresent()) {
                Employee employee = empOpt.get();

                return User.builder()
                        .username(employee.getEmail())
                        .password(employee.getPassword())
                        .authorities(Collections.singletonList(authority(employee.getRole())))
                        .disabled(employee.getIsActive() != null && !employee.getIsActive())
                        .build();
            }

            Optional<Admin> adminOpt = adminRepository.findByEmail(username);
            if (adminOpt.isPresent()) {
                Admin admin = adminOpt.get();

                return User.builder()
                        .username(admin.getEmail())
                        .password(admin.getPassword())
                        .authorities(Collections.singletonList(authority(admin.getRole())))
                        .disabled(admin.getIsActive() != null && !admin.getIsActive())
                        .build();
            }

            throw new UsernameNotFoundException("User not found with username: " + username);
        }

        private SimpleGrantedAuthority authority(String role) {
            if (!role.startsWith("ROLE_")) {
                role = "ROLE_" + role;
            }
            return new SimpleGrantedAuthority(role);
        }
}
