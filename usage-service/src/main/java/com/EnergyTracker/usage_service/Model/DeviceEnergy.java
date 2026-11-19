package com.EnergyTracker.usage_service.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceEnergy{
    private Long  deviceId;
    private double  energyConsumed;
    private Long userId;
}



