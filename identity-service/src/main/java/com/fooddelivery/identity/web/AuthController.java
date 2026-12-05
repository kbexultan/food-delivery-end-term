package com.fooddelivery.identity.web;

import com.fooddelivery.identity.application.AuthService;
import com.fooddelivery.identity.application.IssuedToken;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.web.dto.LoginRequest;
import com.fooddelivery.identity.web.dto.RegisterRequest;
import com.fooddelivery.identity.web.dto.TokenResponse;
import com.fooddelivery.identity.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Открытые эндпоинты (без токена): регистрация и логин.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    public AuthController(AuthService authService, UserMapper userMapper) {
        this.authService = authService;
        this.userMapper = userMapper;
    }

    // 201 Created + заголовок Location с адресом нового пользователя
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(
                request.email(), request.password(), request.fullName(), request.phone(), request.role());

        URI location = URI.create("/api/v1/users/" + user.getId());
        return ResponseEntity.created(location).body(userMapper.toResponse(user));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        IssuedToken token = authService.login(request.email(), request.password());
        return userMapper.toResponse(token);
    }
}
