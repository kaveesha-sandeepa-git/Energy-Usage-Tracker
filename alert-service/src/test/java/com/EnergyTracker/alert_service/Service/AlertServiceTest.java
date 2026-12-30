package com.EnergyTracker.alert_service.Service;

import com.EnergyTracker.alert_service.Kafka.Event.AlertingEvent;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AlertServiceTest {

    @Test
    void forwardsKafkaAlertToEmailService() {
        EmailService emailService = mock(EmailService.class);
        AlertService alertService = new AlertService(emailService);
        AlertingEvent event = AlertingEvent.builder()
                .userId(9L)
                .message("Energy threshold exceeded")
                .threshold(10.0)
                .energyConsumed(12.5)
                .email("user@example.com")
                .build();

        alertService.energyConsumedAlertEvent(event);

        verify(emailService).sendEmail(
                "user@example.com",
                "Energy Usage Alert for use 9",
                "Alert : Energy threshold exceeded\nThreshold : 10.0\nEnergy Consumed : 12.5",
                9L
        );
    }
}
