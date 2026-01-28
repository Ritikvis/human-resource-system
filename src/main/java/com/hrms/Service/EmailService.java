package com.hrms.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service 
public class EmailService {


    @Autowired
    private JavaMailSender javaMailSender;

    @Async
    public String sendResetPasswordToken(String to, String token, String name) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        String resetLink = "http://localhost:8080/api/auth/reset-password?token=" + token;

        String content = "Hello " + name + ",<br><br>"
                + "You requested to reset your password.<br>"
                + "Click the link below to reset your password:<br>"
                + "<a href=\"" + resetLink + "\">Reset Password</a>"
                + "<br><br><i>Note: This link will expire in 1 hour.</i>"
                + "<br><br>Best regards,"
                + "<br>HRMS Team";

        helper.setTo(to);
        helper.setSubject("Password Reset Request");
        helper.setText(content, true);

        javaMailSender.send(mimeMessage);
        return "Success";
    }

     @Async
     public String sendPasswordChangedNotification(String to, String name) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);

        String content = "Hello " + name + ",<br><br>"
                + "Your password has been successfully changed.<br>"
                + "If you did not perform this action, please contact our support immediately.<br><br>"
                + "Best regards,<br>"
                + "HRMS Team";

        helper.setTo(to);
        helper.setSubject("Your password was changed successfully");
        helper.setText(content, true);

        javaMailSender.send(mimeMessage);
        return "Success";
    }
    
}
