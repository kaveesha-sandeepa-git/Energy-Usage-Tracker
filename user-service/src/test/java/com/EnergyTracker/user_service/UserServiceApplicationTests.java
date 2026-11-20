package com.EnergyTracker.user_service;

import com.EnergyTracker.user_service.Entity.User;
import com.EnergyTracker.user_service.Repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
@Disabled
class UserServiceApplicationTests {

    public static final int NUM_OF_USERS = 10;
    @Autowired
    private UserRepository userRepository;

	@Test
	void contextLoads() {
	}

    @Disabled
    @Test
    void addUsersIntoDb(){

        for(int i = 0; i <= NUM_OF_USERS; i++){
            User user = User.builder()
                    .name("User" + i)
                    .surname("surname" + i)
                    .email("user" + i + "@example.com")
                    .address(i + "example st")
                    .alerting(i % 2 == 0)
                    .energyAlertingThreshold(1000.0 + i)
                    .build();
            userRepository.save(user);
        }

        log.info("User repository :{}", userRepository.findAll());
    }

}
