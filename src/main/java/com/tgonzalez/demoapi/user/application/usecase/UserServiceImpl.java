package com.tgonzalez.demoapi.user.application.usecase;

import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import com.tgonzalez.demoapi.user.domain.exception.UserNotFoundException;
import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.valueobjects.Email;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserId;
import com.tgonzalez.demoapi.user.domain.valueobjects.UserName;
import com.tgonzalez.demoapi.user.domain.factory.UserFactory;
import com.tgonzalez.demoapi.user.domain.model.events.UserCreatedEvent;
import com.tgonzalez.demoapi.user.domain.ports.inbound.UserServicePort;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserEventPublisherPort;
import com.tgonzalez.demoapi.user.domain.ports.outbound.UserRepositoryPort;

@Service
public class UserServiceImpl implements UserServicePort {
    private final UserRepositoryPort userRepository;
    private final UserEventPublisherPort userEventPublisher;

    public UserServiceImpl(final UserRepositoryPort userRepository,
                           final UserEventPublisherPort userEventPublisher) {
        this.userRepository = userRepository;
        this.userEventPublisher = userEventPublisher;
    }

    @Override
    @Transactional
    public Mono<User> createUser(final String name, final String email) {
        final UserName userName = new UserName(name);
        final Email userEmail = new Email(email);

        return userRepository.existsByEmail(userEmail)
                             .flatMap(exists -> {
                                 if (Boolean.TRUE.equals(exists)) {
                                     return Mono.error(new IllegalArgumentException("Email already in use: " + email));
                                 }
                                 final User newUser = UserFactory.newUser(userName.value(), userEmail.value());
                                 return userRepository.save(newUser)
                                                      .switchIfEmpty(Mono.error(
                                                              new RuntimeException("Unable to save user"))
                                                      )
                                                      .doOnSuccess(saved -> userEventPublisher.publish(
                                                              new UserCreatedEvent(
                                                                      saved.id(),
                                                                      saved.name(),
                                                                      saved.email(),
                                                                      null)
                                                      ));
                             });
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<User> getUserById(final Long id) {
        final UserId userId = new UserId(id);
        return userRepository.findById(userId)
                             .switchIfEmpty(Mono.error(new UserNotFoundException(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<User> filterAndSortUsers(final String emailDomain, final boolean sortByNameAsc) {
        if (emailDomain == null || emailDomain.isBlank()) {
            return Flux.empty();
        }

        final String suffix = emailDomain.startsWith("@") ? emailDomain : "@" + emailDomain;
        final Comparator<User> byNameIgnoreCase =
                Comparator.comparing(user -> user.name().value(), String.CASE_INSENSITIVE_ORDER);
        final Comparator<User> comparator = sortByNameAsc ? byNameIgnoreCase : byNameIgnoreCase.reversed();

        return userRepository.findAll()
                             .filter(user -> user.email().value().endsWith(suffix))
                             .sort(comparator)
                             .limitRate(100); // Add backpressure control
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<Map<String, Long>> countUsersByDomain() {
        return userRepository.findAll()
                             .map(User::email)
                             .filter(email -> email.value().contains("@"))
                             .map(Email::domain)
                             .collect(Collectors.groupingBy(domain -> domain, Collectors.counting()))
                             .defaultIfEmpty(Map.of());
    }
}
