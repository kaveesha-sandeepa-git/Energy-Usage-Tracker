package com.EnergyTracker.insight_service.Dto;

import lombok.Builder;
import lombok.Data;

@Builder

public record InsightDto(
        Long userId,
        String tips,
        double energyUsage
) {
}
