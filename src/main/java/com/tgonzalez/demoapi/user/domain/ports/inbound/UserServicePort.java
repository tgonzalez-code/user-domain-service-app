package com.tgonzalez.demoapi.user.domain.ports.inbound;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import java.util.Map;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserServicePort {
    Mono<User> createUser(String name, String email);
    Mono<User> getUserById(Long id);
    Flux<User> getAllUsers();
    Flux<User> filterAndSortUsers(String emailDomain, boolean sortByNameAsc);
    Mono<Map<String, Long>> countUsersByDomain();
}
