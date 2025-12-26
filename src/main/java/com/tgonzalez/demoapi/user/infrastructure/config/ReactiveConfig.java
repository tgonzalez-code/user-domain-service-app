package com.tgonzalez.demoapi.user.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Configuration
public class ReactiveConfig {
    @Bean
    public Scheduler jdbcScheduler()
    {
        return Schedulers.boundedElastic();
    }
}
