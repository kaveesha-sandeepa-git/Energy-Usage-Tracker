package com.EnergyTracker.ingestion_service.Service;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Kafka.Event.EnergyUsageEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {
    private final KafkaTemplate<String, EnergyUsageEvent> kafkaTemplate;

    public void ingestEnergyUsage(EnergyUsageDto energyUsageDto) {

        EnergyUsageEvent energyUsageEvent = EnergyUsageEvent.builder()
                .deviceId(energyUsageDto.deviceId())
                .energyConsumed(energyUsageDto.energyConsumed())
                .timestamp(energyUsageDto.timestamp())
                .build();

        kafkaTemplate.send("energy-usage", energyUsageEvent);
        log.info("ingested energy usage event: {}", energyUsageEvent);
    }

}
