package com.EnergyTracker.ingestion_service;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class EnergyUsageDtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidUsage() {
        EnergyUsageDto dto = EnergyUsageDto.builder()
                .deviceId(1L)
                .energyConsumed(new BigDecimal("0.25"))
                .timestamp(Instant.now())
                .build();

        assertThat(validator.validate(dto)).isEmpty();
    }

    @Test
    void rejectsInvalidUsage() {
        EnergyUsageDto dto = EnergyUsageDto.builder()
                .deviceId(0L)
                .energyConsumed(new BigDecimal("-0.25"))
                .build();

        assertThat(validator.validate(dto)).hasSize(3);
    }
}
