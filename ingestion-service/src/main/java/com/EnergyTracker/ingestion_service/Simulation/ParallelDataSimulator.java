package com.EnergyTracker.ingestion_service.Simulation;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Service.IngestionService;
import jakarta.annotation.PreDestroy;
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
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

@Component
@Slf4j

public class ParallelDataSimulator implements CommandLineRunner {

    private final ExecutorService executorService;
    private final RestTemplate restTemplate = new RestTemplate();
    private final Random random = new Random();
    private final IngestionService ingestionService;

    @Value("${simulation.parallel-threads}")
    private int parallelThreads;

    @Value("${simulation.requests-per-interval}")
    private int requestsPerInterval;


    @Value("${simulation.endpoint}")
    private String ingestionEndpoint;

    public ParallelDataSimulator(IngestionService ingestionService) {
        this.executorService = Executors.newCachedThreadPool();
        this.ingestionService = ingestionService;
    }


    @Override
    public void run(String... args) throws Exception {
        log.info(" ParallelDataSimulator started");

        ((ThreadPoolExecutor) executorService).setCorePoolSize(parallelThreads);
    }

    @Scheduled(fixedRateString = "${simulation.interval-ms}")
    public void sendMockData() {
        //implementing of sending mock data using multiplr threads

        int batchSize = requestsPerInterval / parallelThreads;
        int remainder = requestsPerInterval % parallelThreads;

        for (int i = 0; i < parallelThreads; i++) {
            int requestForThread = batchSize + (i < remainder ? 1 : 0);
            executorService.submit(() -> {
                for (int j = 0; j < requestForThread; j++) {
                    EnergyUsageDto dto = EnergyUsageDto.builder()
                            .deviceId(random.nextLong(1, 6))
                            .energyConsumed(BigDecimal.valueOf(Math.round(random.nextDouble(0.0, 2.0) * 100.0) / 100.0))
                            .timestamp(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant())
                            .build();

                    try {
                        HttpHeaders headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        HttpEntity<EnergyUsageDto> entity = new HttpEntity<>(dto, headers);
                        restTemplate.postForEntity(ingestionEndpoint, entity, Void.class);
                        log.info("Send mock data : {}",dto);

                    }catch (Exception ex){
                        log.error("Error while send mock data : {}",ex.getMessage());
                    }
                }
            });
        }


    }
    @PreDestroy
    public void shutdown(){
        executorService.shutdown();
        log.info(" ParallelDataSimulator shutdown");
    }
}
