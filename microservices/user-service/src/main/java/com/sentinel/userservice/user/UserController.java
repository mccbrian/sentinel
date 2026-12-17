package com.sentinel.userservice.user;

import com.sentinel.userservice.user.dto.CreateUserRequest;
import com.sentinel.userservice.user.dto.UpdateUserStatusRequest;
import com.sentinel.userservice.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.create(request.email(), request.firstName(), request.lastName());

        URI location = URI.create("/api/v1/users/" + user.getId());

        return ResponseEntity.created(location).body(UserResponse.from(user));
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable UUID userId) {
        User user = userService.get(userId);

        return UserResponse.from(user);
    }

    @PatchMapping("/{userId}/status")
    public UserResponse updateUserStatus(@PathVariable UUID userId, @Valid @RequestBody UpdateUserStatusRequest request) {

        User user = userService.updateStatus(userId, request.status());

        return UserResponse.from(user);
    }

}