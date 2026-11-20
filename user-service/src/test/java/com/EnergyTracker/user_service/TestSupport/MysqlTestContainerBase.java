package com.EnergyTracker.user_service.TestSupport;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.mysql.MySQLContainer;

public abstract class MysqlTestContainerBase {

    @ServiceConnection
    @Container
    static MySQLContainer mysql = new  MySQLContainer("mysql:8.3.0")
            .withDatabaseName("home_energy_tracker")
            .withUsername("root")
            .withPassword("root");
}
