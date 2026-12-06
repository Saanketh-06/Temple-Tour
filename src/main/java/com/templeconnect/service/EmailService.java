

package com.templeconnect.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(toEmail);
        message.setSubject("TempleConnect - Email Verification OTP");

        message.setText(
                "Hello,\n\n" +
                "Your TempleConnect verification OTP is: " + otp +
                "\n\nThis OTP is valid for 5 minutes." +
                "\n\nPlease do not share this OTP with anyone." +
                "\n\nRegards,\nTempleConnect Team"
        );

        mailSender.send(message);
    }
}
