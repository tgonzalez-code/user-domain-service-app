package com.tgonzalez.demoapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@ConfigurationPropertiesScan
@EnableR2dbcRepositories(basePackages = "com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.repository")
@EntityScan(basePackages = "com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity")
@SpringBootApplication(scanBasePackages = "com.tgonzalez.demoapi")
@EnableDiscoveryClient
public class DemoApplication {
    public static void main(final String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
