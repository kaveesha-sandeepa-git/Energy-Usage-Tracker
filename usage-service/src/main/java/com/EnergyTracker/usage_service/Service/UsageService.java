package com.EnergyTracker.usage_service.Service;

import com.EnergyTracker.usage_service.Client.DeviceClient;
import com.EnergyTracker.usage_service.Client.UserClient;
import com.EnergyTracker.usage_service.Dto.DeviceDto;
import com.EnergyTracker.usage_service.Dto.UsageDto;
import com.EnergyTracker.usage_service.Dto.UserDto;
import com.EnergyTracker.usage_service.Kafka.Event.AlertingEvent;
import com.EnergyTracker.usage_service.Kafka.Event.EnergyUsageEvent;
import com.EnergyTracker.usage_service.Model.Device;
import com.EnergyTracker.usage_service.Model.DeviceEnergy;
import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j

public class UsageService {

    private final KafkaTemplate<String, AlertingEvent> kafkaTemplate;
    private final InfluxDBClient influxDBClient;
    private final DeviceClient deviceClient;
    private final UserClient userClient;
    private final Set<Long> usersAboveThreshold = ConcurrentHashMap.newKeySet();
    @Value("${influx.bucket}")
    private String influxBucket;
    @Value("${influx.org}")
    private String influxOrg;

    public UsageService(InfluxDBClient influxDBClient, DeviceClient deviceClient, UserClient userClient, KafkaTemplate<String, AlertingEvent> kafkaTemplate) {
        this.influxDBClient = influxDBClient;
        this.deviceClient = deviceClient;
        this.userClient = userClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "energy-usage", groupId = "usage-service")
    public void energyUsageEvent(EnergyUsageEvent energyUsageEvent) {
//        log.info("Received energy usage event: {}", energyUsageEvent);

        Point point = Point.measurement("energy_usage")
                .addTag("deviceId", String.valueOf(energyUsageEvent.deviceId()))
                .addField("energyConsumed", energyUsageEvent.energyConsumed())
                .time(energyUsageEvent.timestamp(), WritePrecision.MS);
        influxDBClient.getWriteApiBlocking().writePoint(influxBucket, influxOrg, point);

//        log.info("Received deviceId: {}", energyUsageEvent.deviceId());
//        log.info("Received energyConsumed: {}", energyUsageEvent.energyConsumed());
//        log.info("Received timestamp: {}", energyUsageEvent.timestamp());

    }

    //runs every ten seconds
    @Scheduled(cron = "*/10 * * * * *")
    public void aggregateDeviceEnergyUsage() {

        final Instant now = Instant.now();
        final Instant oneHourAgo = now.minusSeconds(3600);

        String fluxQuery = String.format("""
                        from(bucket: "%s")
                            |> range(start: time(v: "%s"), stop: time(v: "%s"))
                            |> filter(fn: (r) => r["_measurement"] == "energy_usage")
                            |> filter(fn: (r) => r["_field"] == "energyConsumed")
                            |> group(columns: ["deviceId"])
                            |> sum(column: "_value")
                        """,
                influxBucket,
                oneHourAgo.toString(),
                now
        );

        QueryApi queryApi = influxDBClient.getQueryApi();

        List<FluxTable> tables = queryApi.query(fluxQuery, influxOrg);

        List<DeviceEnergy> deviceEnergies = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                String deviceIdStr = (String) record.getValueByKey("deviceId");
                Double energyConsumed = record.getValueByKey("_value") instanceof Number ? ((Number) record.getValueByKey("_value")).doubleValue() : 0.0;

                deviceEnergies.add(
                        DeviceEnergy.builder()
                                .deviceId(Long.valueOf(deviceIdStr))
                                .energyConsumed(energyConsumed)
                                .build()
                );


            }
        }
        log.info("Aggregated deviceEnergies: {}", deviceEnergies);

        for (DeviceEnergy deviceEnergy : deviceEnergies) {
            try {
                final DeviceDto deviceResponse = deviceClient.getDeviceById(deviceEnergy.getDeviceId());

                if (deviceResponse == null || deviceResponse.id() == null) {
                    log.warn("Device with id {} has no deviceId", deviceEnergy.getDeviceId());
                    continue;
                }
                deviceEnergy.setUserId(deviceResponse.userId());

            } catch (Exception e) {
                log.warn("Device with id {} has no deviceId", deviceEnergy.getDeviceId());
            }


        }

        // remove device with no user ids
        deviceEnergies.removeIf(
                de -> de.getUserId() == null
        );

        //get user device mapping aggregate per user
        Map<Long, List<DeviceEnergy>> userDeviceEnergyMap = deviceEnergies.stream().collect(Collectors.groupingBy(DeviceEnergy::getUserId));
        usersAboveThreshold.removeIf(userId -> !userDeviceEnergyMap.containsKey(userId));

        log.info("Aggregated userDeviceEnergyMap: {}", userDeviceEnergyMap);

        //users energy comsuption thresolds
        List<Long> userIds = new ArrayList<>(userDeviceEnergyMap.keySet());
        final Map<Long, Double> userThresholdMap = new HashMap<>();
        final Map<Long, String> userEmailMap = new HashMap<>();

        for (final Long userId : userIds) {
            try {
                UserDto userDto = userClient.getUserById(userId);
                if (userDto == null || userDto.id() == null) {
                    log.warn("User not found or alerting disabled for Id: {}", userId);
                    continue;
                }
                if (!userDto.alerting()) {
                    usersAboveThreshold.remove(userId);
                    log.info("Alerting is disabled for user {}", userId);
                    continue;
                }
                userThresholdMap.put(userId, userDto.energyAlertingThreshold());
                userEmailMap.put(userId, userDto.email());
            } catch (Exception e) {
                log.warn("Failed to fetch the Id: {}", userId);
            }
        }

        log.info("User threshold map: {}", userThresholdMap);

        //check the thresholds against aggreagated usage
        final List<Long> alertUsers = new ArrayList<>(userThresholdMap.keySet());

        for (final Long userId : alertUsers) {
            final Double threshold = userThresholdMap.get(userId);
            final List<DeviceEnergy> devices = userDeviceEnergyMap.get(userId);

            final Double totalConsumption = devices.stream().mapToDouble(DeviceEnergy::getEnergyConsumed).sum();

            if (totalConsumption > threshold && usersAboveThreshold.add(userId)) {
                log.info("ALERT : user id {} has exceeded the energy threshold total consumption: {} threshold: {}", userId, totalConsumption, threshold);
                //put msg in to the kafka alert topic
                final AlertingEvent alertingEvent = AlertingEvent.builder()
                        .userId(userId)
                        .threshold(threshold)
                        .message("energy consumption threshold exceeded")
                        .energyConsumed(totalConsumption)
                        .email(userEmailMap.get(userId))
                        .build();

                kafkaTemplate.send("energy-alert", alertingEvent)
                        .whenComplete((result, failure) -> {
                            if (failure != null) {
                                usersAboveThreshold.remove(userId);
                                log.error("Failed to publish energy alert for user {}", userId, failure);
                            }
                        });

            } else if (totalConsumption <= threshold) {
                usersAboveThreshold.remove(userId);
                log.info("USer id {} is not within the energy threshold" +
                        "Total consumption :{} threshold {}", userId, totalConsumption, threshold);
            }
        }


    }

    public UsageDto getXDaysUsageForUser(Long userId, int days) {
        log.info("Getting usage for user {} for {} days", userId, days);
        final List<DeviceDto> devicesDto = deviceClient.getAllDevicesForUser(userId);

        final List<Device> devices = new ArrayList<>();

        for (DeviceDto deviceDto : devicesDto) {
            devices.add(
                    Device.builder()
                            .id(deviceDto.id())
                            .name(deviceDto.name())
                            .type(deviceDto.type())
                            .location(deviceDto.location())
                            .userId(deviceDto.userId())
                            .build()
            );
        }

        if (devices == null || devices.isEmpty()) {
            return UsageDto.builder()
                    .userId(userId)
                    .devices(null)
                    .build();
        }

        //build a set of device ids to filter flux query
        List<String> deviceIdStrings = devices.stream()
                .map(Device::getId)
                .filter(Objects::nonNull)
                .map(String::valueOf)
                .toList();

        if (deviceIdStrings.isEmpty()) {
            return UsageDto.builder()
                    .userId(userId)
                    .devices(List.of())
                    .build();
        }

        final Instant now = Instant.now();

        final Instant start = now.minusSeconds((long) days * 24 * 3600);

        //build device filter "r[\"deviceId\"] == \"1\"" or "r[\"deviceId\"] == \"2\""
        final String deviceFilter = deviceIdStrings
                .stream().map(idStr -> String.format("r[\"deviceId\"] == \"%s\"", idStr)).collect(Collectors.joining(" or "));

        String fluxQuery = String.format("""
                        from(bucket: "%s")
                            |> range(start: time(v: "%s"), stop: time(v: "%s"))
                            |> filter(fn: (r) => r["_measurement"] == "energy_usage")
                            |> filter(fn: (r) => r["_field"] == "energyConsumed")
                            |> filter(fn (r) => %s)
                            |> group(columns : ["deviceId"])
                            |> sum(column: "_value")
                        """,
                influxBucket,
                start.toString(),
                now,
                deviceFilter
        );

        final Map<Long, Double> aggregatedMap = new HashMap<>();

        try {
            QueryApi queryApi = influxDBClient.getQueryApi();
            List<FluxTable> tables = queryApi.query(fluxQuery, influxOrg);

            for (FluxTable table : tables) {
                for (FluxRecord record : table.getRecords()) {
                    Object deviceIdObj = record.getValueByKey("deviceId");
                    String deviceIdStr = deviceIdObj == null ? null : deviceIdObj.toString();
                    if (deviceIdStr == null) continue;

                    Double energyConsumed = record.getValueByKey("_value") instanceof Number ? ((Number) record.getValueByKey("_value")).doubleValue() : 0.0;

                    try {
                        Long deviceId = Long.valueOf(deviceIdStr);
                        aggregatedMap.put(deviceId, aggregatedMap.getOrDefault(deviceId, 0.0) + energyConsumed);
                    } catch (Exception e) {
                        log.warn("Failed to parse device id {} as energy consumed", deviceIdStr);
                    }
                }
            }
        } catch (Exception e) {
            log.error("failed to query influxdb for user {} usage over {} days :{}", userId, days, e.getMessage());

            devices.forEach(d -> d.setEnergyConsumed(0.0));
            return UsageDto.builder()
                    .userId(userId)
                    .devices(null)
                    .build();
        }

        //populate the aggragated energy consumed per device
        for (Device device : devices) {
            if (device == null || device.getId() == null) continue;
            device.setEnergyConsumed(aggregatedMap.getOrDefault(device.getId(), 0.0));
        }

        log.info("Aggregated energy consumption for user {} : {}", userId, aggregatedMap);

        final List<DeviceDto> resultDevices = devices.stream()
                .map(
                        d -> DeviceDto.builder()
                                .id(d.getId())
                                .name(d.getName())
                                .type(d.getType())
                                .location(d.getLocation())
                                .userId(d.getUserId())
                                .energyConsumed(d.getEnergyConsumed())
                                .build()
                ).toList();

        return UsageDto.builder()
                .userId(userId)
                .devices(resultDevices)
                .build();


    }
}
