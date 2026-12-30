package com.EnergyTracker.ingestion_service.Controller;

import com.EnergyTracker.ingestion_service.Dto.EnergyUsageDto;
import com.EnergyTracker.ingestion_service.Service.IngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/ingestion")
@RequiredArgsConstructor
public class IngestionController {
    private final IngestionService ingestionService;

    @PostMapping
    public CompletableFuture<ResponseEntity<Void>> ingestData(@Valid @RequestBody EnergyUsageDto energyUsageDto) {
        return ingestionService.ingestEnergyUsage(energyUsageDto)
                .thenApply(result -> ResponseEntity.accepted().build());
    }

}
