package com.EnergyTracker.alert_service.Service;

import com.EnergyTracker.alert_service.Entity.Alert;
import com.EnergyTracker.alert_service.Repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final AlertRepository alertRepository;


    public void sendEmail(String to, String subject, String body, Long userId) {
        log.info("Sending email to {}, subject {}, body {}", to, subject, body);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setFrom("kaveesha@123.com");
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
            final Alert alertSent = Alert.builder()
                    .sent(true)
                    .createdAt(LocalDateTime.now())
                    .userId(userId)
                    .build();

            alertRepository.save(alertSent);

            //save it in the sql db

        } catch (MailException e) {
            log.error("Error sending email to {}", to, e);

            final Alert alertSent = Alert.builder()
                    .sent(false)
                    .createdAt(LocalDateTime.now())
                    .userId(userId)
                    .build();
            alertRepository.save(alertSent);
            throw e;
        }
        log.info("Email sent to {}",to) ;

    }


}
