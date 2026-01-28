package com.hrms.Controller;

import com.hrms.DTOS.AuthRequest;
import com.hrms.DTOS.AuthResponse;
import com.hrms.DTOS.EmployeeCreateRequest;
import com.hrms.Entity.Employee;
import com.hrms.Security.JwtUtils;
import com.hrms.Service.AuthService;
import com.hrms.Service.EmployeeService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.hrms.DTOS.ForgotPasswordRequest;
import com.hrms.DTOS.ResetPasswordRequest;
import com.hrms.DTOS.TokenRefreshRequest;
import com.hrms.DTOS.AdminRegisterRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private com.hrms.Service.AdminService adminService;

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Employee> register(@RequestBody EmployeeCreateRequest registerRequest) {
        Employee employee = employeeService.createEmployee(registerRequest);
        return ResponseEntity.ok(employee);
    }

    @PostMapping("/register-owner")
    public ResponseEntity<com.hrms.Entity.Admin> registerOwner(@RequestBody AdminRegisterRequest req) {
        return ResponseEntity.ok(adminService.registerAdmin(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequest.getUsername(),
                        authRequest.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        String jwtToken = jwtUtils.generateToken(userDetails);

        com.hrms.Entity.RefreshToken refreshToken = authService.createRefreshToken(userDetails.getUsername());

        AuthResponse authResponse = AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken.getToken())
                .expiresIn(jwtUtils.getExpirationTime())
                .build();

        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody TokenRefreshRequest request) {
        return authService.findByToken(request.getRefreshToken())
                .map(authService::verifyExpiration)
                .map(com.hrms.Entity.RefreshToken::getUserEmail)
                .map(userEmail -> {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
                    String token = jwtUtils.generateToken(userDetails);
                    return ResponseEntity.ok(AuthResponse.builder()
                            .token(token)
                            .refreshToken(request.getRefreshToken())
                            .expiresIn(jwtUtils.getExpirationTime())
                            .build());
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
         String authHeader = request.getHeader("Authorization");
         if (authHeader != null && authHeader.startsWith("Bearer ")) {
             String token = authHeader.substring(7);
            authService.blacklistToken(token);
         }
         return ResponseEntity.ok("Logged out successfully");
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok("Password reset link sent to your email");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request , @RequestParam String token) {
        authService.resetPassword(token, request.getNewPassword());
        return ResponseEntity.ok("Password reset successfully");
    }
}
