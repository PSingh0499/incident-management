package com.rmg.incident_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendResetEmail(String to, String token) {

        SimpleMailMessage message = new SimpleMailMessage();

//        message.setFrom("IncidentManagementTeam@gmail.com");
        message.setTo(to);
        message.setSubject("Password Reset Request - Incident Management");

        message.setText(
                "Hello,\n\n" +
                        "We received a request to reset your password.\n\n" +
                        "Your password reset token is: " + token + "\n\n" +
                        "This token expires in 5 minutes.\n\n" +
                        "If you did not request this, please ignore this email.\n\n" +
                        "Regards,\nIncident Management Team"
        );

        mailSender.send(message);
    }
}