package com.tgonzalez.demoapi.user.infrastructure.reactive.webflux;

import com.tgonzalez.demoapi.user.domain.model.entities.User;
import com.tgonzalez.demoapi.user.domain.ports.inbound.UserServicePort;
import com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto.CreateUserRequest;
import com.tgonzalez.demoapi.user.infrastructure.reactive.webflux.dto.CreateUserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/rx/users")
@Validated
public class UserReactiveController {
    private final UserServicePort userService;

    public UserReactiveController(final UserServicePort userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CreateUserResponse> create(@RequestBody final CreateUserRequest req) {
        return userService.createUser(req.name(), req.email())
                          .map(this::toResponse);
    }

    @GetMapping("/{id}")
    public Mono<CreateUserResponse> getById(@PathVariable final Long id) {
        return userService.getUserById(id)
                          .map(this::toResponse);
    }

    @GetMapping
    public Flux<CreateUserResponse> getAll() {
        return userService.getAllUsers()
                          .map(this::toResponse);
    }

    @GetMapping("/filter")
    public Flux<CreateUserResponse> filter(@RequestParam final String domain,
                                           @RequestParam(defaultValue = "true") final boolean asc) {
        return userService.filterAndSortUsers(domain, asc)
                          .map(this::toResponse);
    }

    private CreateUserResponse toResponse(final User u) {
        return new CreateUserResponse(
                u.id() != null ? u.id().value() : null,
                u.name().value(),
                u.email().value());
    }
}
