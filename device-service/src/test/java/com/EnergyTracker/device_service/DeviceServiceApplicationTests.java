package com.EnergyTracker.device_service;

import com.EnergyTracker.device_service.Entity.Device;
import com.EnergyTracker.device_service.Model.DeviceType;
import com.EnergyTracker.device_service.Repository.DeviceRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class DeviceServiceApplicationTests {

    public static final int NUMBER_OF_DEVICES = 200;
    public static final int NUM_OF_USERS = 10;
    @Autowired
    private DeviceRepository deviceRepository;

	@Test
	void contextLoads() {
	}

    @Disabled
    @Test
    void createDevices(){
        for(int i = 1; i <= NUMBER_OF_DEVICES; i++ ){
            var device  = Device.builder()
                    .name("Device"+i)
                    .type(DeviceType.values()[i % DeviceType.values().length])
                    .location("Location" + (1 % 3) +1)
                    .userId((long) ((i % NUM_OF_USERS) + 1))
                    .build();
            deviceRepository.save(device);
        }

        log.info("Device saved Successfully");

    }

}
