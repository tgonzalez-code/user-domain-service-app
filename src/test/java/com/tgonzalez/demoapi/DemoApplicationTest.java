package com.tgonzalez.demoapi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class DemoApplicationTest {

    @Test
    @DisplayName("main should start when optional infrastructure is disabled")
    void mainRuns() {
        assertDoesNotThrow(() -> DemoApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--eureka.client.enabled=false",
                "--spring.cloud.discovery.enabled=false",
                "--spring.cloud.config.enabled=false",
                "--spring.cloud.gateway.enabled=false",
                "--spring.autoconfigure.exclude=org.springframework.cloud.gateway.config.GatewayAutoConfiguration,org.springframework.cloud.gateway.config.GatewayMetricsAutoConfiguration"
        }));
    }
}
