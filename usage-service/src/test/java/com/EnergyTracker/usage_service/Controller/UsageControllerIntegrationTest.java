package com.EnergyTracker.usage_service.Controller;

import com.EnergyTracker.usage_service.Dto.DeviceDto;
import com.EnergyTracker.usage_service.Dto.UsageDto;
import com.EnergyTracker.usage_service.Service.UsageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsageController.class)
class UsageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsageService usageService;

    @Test
    void returnsUserUsageForRequestedPeriod() throws Exception {
        given(usageService.getXDaysUsageForUser(5L, 7))
                .willReturn(UsageDto.builder()
                        .userId(5L)
                        .devices(List.of(DeviceDto.builder()
                                .id(11L)
                                .name("Fridge")
                                .energyConsumed(12.5)
                                .build()))
                        .build());

        mockMvc.perform(get("/api/v1/usage/5").queryParam("days", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(5))
                .andExpect(jsonPath("$.devices[0].name").value("Fridge"))
                .andExpect(jsonPath("$.devices[0].energyConsumed").value(12.5));

        verify(usageService).getXDaysUsageForUser(5L, 7);
    }

    @Test
    void usesThreeDayDefaultWhenPeriodIsOmitted() throws Exception {
        given(usageService.getXDaysUsageForUser(5L, 3))
                .willReturn(UsageDto.builder().userId(5L).devices(List.of()).build());

        mockMvc.perform(get("/api/v1/usage/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devices").isEmpty());

        verify(usageService).getXDaysUsageForUser(5L, 3);
    }
}
