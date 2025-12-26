package com.tgonzalez.demoapi.user.infrastructure.config;

import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Logs the number of users present after Flyway runs, so we know
 * whether the seed (V1__init.sql) was applied on startup.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeedVerifier implements ApplicationRunner {

    private final UserRepository userRepository;

    @Override
    public void run(final ApplicationArguments args) {
        userRepository.count()
                      .doOnSubscribe(sub -> log.info("Verifying seeded users after migration..."))
                      .doOnError(e -> log.warn("Could not verify seed: {}", e.getMessage()))
                      .subscribe(count -> log.info("Seed check: {} users present in DB", count));
    }
}
