package com.EnergyTracker.ingestion_service.Controller;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Kafka.Event.EnergyUsageEvent;
import com.EnergyTracker.ingestion_service.Service.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngestionController.class)
class IngestionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngestionService ingestionService;

    @Test
    void acknowledgesValidUsageAfterKafkaPublishCompletes() throws Exception {
        given(ingestionService.ingestEnergyUsage(any(EnergyUsageDto.class)))
                .willReturn(CompletableFuture.completedFuture((SendResult<String, EnergyUsageEvent>) null));

        var result = mockMvc.perform(post("/api/v1/ingestion")
                        .contentType("application/json")
                        .content("""
                                {"deviceId":3,"energyConsumed":0.75,"timestamp":"2026-12-30T08:00:00Z"}
                                """))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isAccepted());

        verify(ingestionService).ingestEnergyUsage(any(EnergyUsageDto.class));
    }

    @Test
    void rejectsInvalidUsageBeforePublishing() throws Exception {
        mockMvc.perform(post("/api/v1/ingestion")
                        .contentType("application/json")
                        .content("""
                                {"deviceId":0,"energyConsumed":-0.75}
                                """))
                .andExpect(status().isBadRequest());
    }
}
