package com.EnergyTracker.insight_service.Controller;

import com.EnergyTracker.insight_service.Dto.InsightDto;
import com.EnergyTracker.insight_service.Service.InsightService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InsightController.class)
class InsightControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InsightService insightService;

    @Test
    void returnsOverviewFromRestApi() throws Exception {
        given(insightService.getOverview(5L))
                .willReturn(InsightDto.builder()
                        .userId(5L)
                        .tips("Shift heavy usage to off-peak hours.")
                        .energyUsage(16.2)
                        .build());

        mockMvc.perform(get("/api/v1/insight/overview/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(5))
                .andExpect(jsonPath("$.tips").value("Shift heavy usage to off-peak hours."))
                .andExpect(jsonPath("$.energyUsage").value(16.2));

        verify(insightService).getOverview(5L);
    }

    @Test
    void returnsSavingTipsFromRestApi() throws Exception {
        given(insightService.getSavingTips(5L))
                .willReturn(InsightDto.builder().userId(5L).tips("Turn off unused lights.").energyUsage(16.2).build());

        mockMvc.perform(get("/api/v1/insight/saving-tips/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tips").value("Turn off unused lights."));

        verify(insightService).getSavingTips(5L);
    }
}
