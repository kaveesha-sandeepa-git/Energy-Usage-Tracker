package com.EnergyTracker.ingestion_service.Dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;


@Builder
public record EnergyUsageDto
        (
                @NotNull
                @Positive
                Long deviceId,

                @NotNull
                @DecimalMin(value = "0.0", inclusive = true)
                BigDecimal energyConsumed,

                @NotNull
                @JsonFormat(shape = JsonFormat.Shape.STRING)
                Instant timestamp) {
}
