package com.tgonzalez.demoapi.user.infrastructure.config;

import org.junit.jupiter.api.Test;
import reactor.core.scheduler.Scheduler;

import static org.assertj.core.api.Assertions.assertThat;

class ReactiveConfigTest {

    @Test
    void jdbcSchedulerShouldBeBoundedElastic() {
        ReactiveConfig config = new ReactiveConfig();

        Scheduler scheduler = config.jdbcScheduler();

        assertThat(scheduler).isNotNull();
        assertThat(scheduler.toString().toLowerCase()).contains("elastic");
    }
}
