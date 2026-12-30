package com.EnergyTracker.api_gateway.Routes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.web.servlet.function.RouterFunction;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UsageServiceRouteTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void registersUsageServiceRoute() {
        assertThat(applicationContext.getBean("usageRoutes"))
                .isInstanceOf(RouterFunction.class);
    }
}
