package com.EnergyTracker.ingestion_service.Simulation;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Service.IngestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.Random;
/*this is a singleton simulator where only use one thread to sent requests*/
@Slf4j
@Component
public class ContinuousDataSimulator implements CommandLineRunner {

    private final RestTemplate restTemplate =  new RestTemplate();
    private final Random random = new Random();
    private final IngestionService ingestionService;

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;

    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    public ContinuousDataSimulator(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }


    @Override
    public void run(String... args) throws Exception {
        log.info("Simulation started");
    }

//    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData(){
        for(int i=0;i< requestsPerInterval;i++){
            EnergyUsageDto energyUsageDto = EnergyUsageDto.builder()
                    .deviceId(random.nextLong(1,6))
                    .energyConsumed(BigDecimal.valueOf(Math.round(random.nextDouble(0.0,2.0)*100.0)/100.0))
                    .timestamp(java.time.Instant.now()
                            .atZone(ZoneId.systemDefault()).toInstant())
                    .build();

            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<EnergyUsageDto> request = new HttpEntity<>(energyUsageDto, headers);

                restTemplate.postForEntity(ingestionEndpoint ,request,Void.class);

                log.info("Sent mock data :{}",energyUsageDto);

            }
            catch (Exception e){
                log.error("Error while sending data :{}",e.getMessage());
            }
        }
    }
}
