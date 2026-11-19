package com.EnergyTracker.alert_service.Service;

import com.EnergyTracker.alert_service.Kafka.Event.AlertingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AlertService {

    private final EmailService emailService;

    @KafkaListener(topics = "energy-alert" ,groupId = "alert-service")
    public void energyConsumedAlertEvent(AlertingEvent alertingEvent) {
        log.info("Received alert event : {}", alertingEvent);

        final String subject = "Energy Usage Alert for use " +
                alertingEvent.getUserId();
        final String message = "Alert : " +
                alertingEvent.getMessage()
                + "\nThreshold : " + alertingEvent.getThreshold()
                + "\nEnergy Consumed : " + alertingEvent.getEnergyConsumed();

        emailService.sendEmail(
                alertingEvent.getEmail(),
                subject,
                message,
                alertingEvent.getUserId()
        );



    }
}
