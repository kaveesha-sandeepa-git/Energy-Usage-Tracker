package com.EnergyTracker.ingestion_service.Service;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Kafka.Event.EnergyUsageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {
    private final KafkaTemplate<String, EnergyUsageEvent> kafkaTemplate;

    public CompletableFuture<SendResult<String, EnergyUsageEvent>> ingestEnergyUsage(EnergyUsageDto energyUsageDto) {

        EnergyUsageEvent energyUsageEvent = EnergyUsageEvent.builder()
                .deviceId(energyUsageDto.deviceId())
                .energyConsumed(energyUsageDto.energyConsumed().doubleValue())
                .timestamp(energyUsageDto.timestamp())
                .build();

        return kafkaTemplate.send("energy-usage", energyUsageEvent)
                .whenComplete((result, failure) -> {
                    if (failure != null) {
                        log.error("Failed to publish energy usage event: {}", energyUsageEvent, failure);
                    } else {
                        log.info("Published energy usage event: {}", energyUsageEvent);
                    }
                });
    }

}
