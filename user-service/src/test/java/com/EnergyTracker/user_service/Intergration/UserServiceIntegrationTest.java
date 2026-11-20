package com.EnergyTracker.user_service.Intergration;

import com.EnergyTracker.user_service.DTO.UserDto;
import com.EnergyTracker.user_service.Repository.UserRepository;
import com.EnergyTracker.user_service.TestSupport.MysqlTestContainerBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
public class UserServiceIntegrationTest extends MysqlTestContainerBase {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createUser_viaRestApi_persistAndRetrieveUser() {
        UserDto userDto = UserDto.builder()
                .name("kaveesha")
                .surname("sandeepa")
                .email("kaveesha123@gamil.com")
                .address("232,colombo")
                .alerting(true)
                .energyAlertingThreshold(2000.0)
                .build();

        ResponseEntity<UserDto> response = restTemplate.postForEntity("/api/v1/user", userDto, UserDto.class);


        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("kaveesha");
        assertThat(response.getBody().getSurname()).isEqualTo("sandeepa");
        assertThat(response.getBody().getAddress()).isEqualTo("232,colombo");
        assertThat(response.getBody().getEmail()).isEqualTo("kaveesha123@gamil.com");
        assertThat(response.getBody().isAlerting()).isTrue();
        assertThat(response.getBody().getEnergyAlertingThreshold()).isEqualTo(2000.0);


        ResponseEntity<UserDto> loadedUser = restTemplate.getForEntity("/api/v1/user/" + response.getBody().getId(), UserDto.class);

        assertThat(loadedUser.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loadedUser.getBody()).isNotNull();
        assertThat(loadedUser.getBody().getEmail()).isEqualTo(response.getBody().getEmail());




    }

}
