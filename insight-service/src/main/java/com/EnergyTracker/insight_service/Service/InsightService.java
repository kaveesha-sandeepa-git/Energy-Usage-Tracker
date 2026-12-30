package com.EnergyTracker.insight_service.Service;

import com.EnergyTracker.insight_service.Client.UsageClient;
import com.EnergyTracker.insight_service.Dto.DeviceDto;
import com.EnergyTracker.insight_service.Dto.InsightDto;
import com.EnergyTracker.insight_service.Dto.UsageDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InsightService {

    private final UsageClient usageClient;
    private final ChatClient chatClient;

    public InsightService(UsageClient usageClient, ChatClient chatClient) {
        this.usageClient = usageClient;
        this.chatClient = chatClient;
    }

    public InsightDto getOverview(Long userId) {
        final UsageDto usageDto = usageClient.getDaysUsageUser(userId,3);

        double totalUsage = usageDto.deviceDtoList().stream()
                .mapToDouble(DeviceDto::energyConsumed)
                .sum();

        log.info("calling ollama for user id {} with total usage {} ",userId,totalUsage);

        String prompt = new StringBuilder()
                .append("Analyse the following energy usage data and provide a " +
                        "concise overview with actionable insights")
                .append("This data is the aggregated data for the past 3 days")
                .append("Usage Data:\n")
                .append(usageDto.deviceDtoList())
                .toString();

        String tips = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return InsightDto.builder()
                .userId(userId)
                .tips(tips)
                .energyUsage(totalUsage)
                .build();


    }


    public InsightDto getSavingTips(Long userId) {

//        fetch the data from the usage service
        final UsageDto usageDto = usageClient.getDaysUsageUser(userId,3);

        double totalUsage = usageDto.deviceDtoList().stream()
                .mapToDouble(DeviceDto::energyConsumed)
                .sum();

        log.info("calling ollama for user id {} with total usage {}",userId,totalUsage);

        String prompt = new StringBuilder()
                .append("This is my total consumption over the past 3 days ")
                .append("Now can I reduce my energy consumption? how does it compare to average households?")
                .append("Total energy consumption: \n")
                .append(totalUsage)
                .toString();


        String tips = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return InsightDto.builder()
                .userId(userId)
                .tips(tips)
                .energyUsage(totalUsage)
                .build();

    }
}
