package com.EnergyTracker.device_service.Controller;

import com.EnergyTracker.device_service.Dto.DeviceDto;
import com.EnergyTracker.device_service.Model.DeviceType;
import com.EnergyTracker.device_service.Service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeviceController.class)
class DeviceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @Test
    void createsAndRetrievesDeviceThroughRestApi() throws Exception {
        DeviceDto created = device(7L, "Hall light", DeviceType.LIGHT, 2L);
        given(deviceService.createDevice(any(DeviceDto.class))).willReturn(created);
        given(deviceService.getDeviceById(7L)).willReturn(created);

        mockMvc.perform(post("/api/v1/device/create")
                        .contentType("application/json")
                        .content("""
                                {"name":"Hall light","type":"LIGHT","location":"Hall","userId":2}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Hall light"))
                .andExpect(jsonPath("$.type").value("LIGHT"));

        mockMvc.perform(get("/api/v1/device/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(2));
    }

    @Test
    void updatesDeletesAndListsUserDevicesThroughRestApi() throws Exception {
        DeviceDto updated = device(7L, "Bedroom lamp", DeviceType.LIGHT, 2L);
        given(deviceService.updateDevice(eq(7L), any(DeviceDto.class))).willReturn(updated);
        given(deviceService.getAllDevicesByUserId(2L)).willReturn(List.of(updated));

        mockMvc.perform(put("/api/v1/device/7")
                        .contentType("application/json")
                        .content("""
                                {"name":"Bedroom lamp","type":"LIGHT","location":"Bedroom","userId":2}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bedroom lamp"));

        mockMvc.perform(get("/api/v1/device/user/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7));

        mockMvc.perform(delete("/api/v1/device/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("device deleted"));

        verify(deviceService).deleteDevice(7L);
    }

    private static DeviceDto device(Long id, String name, DeviceType type, Long userId) {
        return DeviceDto.builder()
                .id(id)
                .name(name)
                .type(type)
                .location("Hall")
                .userId(userId)
                .build();
    }
}
