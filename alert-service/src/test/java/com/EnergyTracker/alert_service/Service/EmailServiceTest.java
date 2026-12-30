package com.EnergyTracker.alert_service.Service;

import com.EnergyTracker.alert_service.Entity.Alert;
import com.EnergyTracker.alert_service.Repository.AlertRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;

class EmailServiceTest {

    @Test
    void recordsFailureAndPropagatesMailException() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        AlertRepository alertRepository = mock(AlertRepository.class);
        MailSendException failure = new MailSendException("SMTP unavailable");
        doThrow(failure).when(mailSender).send(any(SimpleMailMessage.class));

        EmailService emailService = new EmailService(mailSender, alertRepository);

        assertThatThrownBy(() -> emailService.sendEmail("user@example.com", "subject", "body", 1L))
                .isSameAs(failure);

        var savedAlert = forClass(Alert.class);
        verify(alertRepository).save(savedAlert.capture());
        assertThat(savedAlert.getValue().isSent()).isFalse();
    }
}
