package com.bloodlink.service;

import com.bloodlink.exception.BusinessRuleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/** Sends plain-text mail. A mail failure must never stop the rest of the request. */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled:false}") boolean mailEnabled,
                        @Value("${spring.mail.username:}") String fromAddress) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    public void send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new BusinessRuleException("An email address is required.");
        }
        if (subject == null || subject.isBlank()) {
            throw new BusinessRuleException("An email subject is required.");
        }
        if (body == null || body.isBlank()) {
            throw new BusinessRuleException("An email message is required.");
        }
        if (!mailEnabled) {
            log.info("Mail is disabled. Would send to {} | {} | {}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            if (fromAddress != null && !fromAddress.isBlank()) {
                message.setFrom(fromAddress);
            }
            mailSender.send(message);
            log.info("Sent email to {}", to);
        } catch (Exception ex) {
            // Keep going. The in-app notification is already saved.
            log.warn("Could not send email to {}: {}", to, ex.getMessage());
        }
    }
}
