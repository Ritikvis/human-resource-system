package com.hrms.Service;

import com.hrms.Entity.Employee;
import com.hrms.Entity.RefreshToken;
import com.hrms.Entity.TokenBlacklist;
import com.hrms.Exceptions.BadReqException;
import com.hrms.Repository.EmployeeRepository;
import com.hrms.Repository.RefreshTokenRepository;
import com.hrms.Repository.TokenBlacklistRepository;
import com.hrms.Security.JwtUtils;

import jakarta.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;

@Service
public class AuthService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TokenBlacklistRepository tokenBlacklistRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Value("${jwt.refresh-token.expiration}")
    private long refreshExpiration;

    @Transactional
    public RefreshToken createRefreshToken(String userEmail) {
        refreshTokenRepository.deleteByUserEmail(userEmail);

        RefreshToken refreshToken = RefreshToken.builder()
                .userEmail(userEmail)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshExpiration))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException("Refresh token was expired. Please make a new signin request");
        }
        return token;
    }

    public boolean isTokenBlacklisted(String token) {
        return tokenBlacklistRepository.existsByToken(token);
    }

    public void forgotPassword(String email) {
        Optional<Employee> employeeOpt = employeeRepository.findByEmail(email);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            String token = UUID.randomUUID().toString();
            employee.setPasswordResetToken(token);
            employee.setPasswordResetTokenExpiration(LocalDateTime.now().plusHours(1));
            employeeRepository.save(employee);
            try {
                String recipientName = employee.getFirstName();
                emailService.sendResetPasswordToken(employee.getEmail(), token, recipientName);
                System.out.println("DEBUG: Password reset email sent to " + email);
            } catch (MessagingException e) {
                e.printStackTrace();
                throw new BadReqException("Failed to send password reset email");
            }
        } else {

            throw new BadReqException("User not found with email: " + email);
        }
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        Optional<Employee> employeeOpt = employeeRepository.findByPasswordResetToken(token);
        if (employeeOpt.isPresent()) {
            Employee employee = employeeOpt.get();
            if (employee.getPasswordResetTokenExpiration().isBefore(LocalDateTime.now())) {
                throw new BadReqException("Reset token expired");
            }
            employee.setPassword(passwordEncoder.encode(newPassword));
            employee.setPasswordResetToken(null);
            employee.setPasswordResetTokenExpiration(null);

            refreshTokenRepository.deleteByUserEmail(employee.getEmail());
            employeeRepository.save(employee);

            try {
                String recipientName = employee.getFirstName(); // or fullName
                emailService.sendPasswordChangedNotification(employee.getEmail(), recipientName);
            } catch (MessagingException e) {
                e.printStackTrace();
                throw new BadReqException("Failed to reset password");
            }

            return;
        }

        throw new BadReqException("Invalid reset token");
    }

    @Transactional
    public void blacklistToken(String token) {
        Instant expiration = jwtUtils.extractExpiration(token).toInstant(); // convert Date → Instant

        TokenBlacklist blacklist = TokenBlacklist.builder()
                .token(token)
                .expiryDate(expiration)
                .build();

        tokenBlacklistRepository.save(blacklist);
    }

}
