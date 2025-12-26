package com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.repository;

import com.tgonzalez.demoapi.user.infrastructure.persistence.r2dbc.entity.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<UserEntity, Long> {
    Mono<Boolean> existsByEmail(String email);
    Mono<UserEntity> findByEmail(String email);
    Flux<UserEntity> findByEmailEndingWithIgnoreCase(String domain);
}
