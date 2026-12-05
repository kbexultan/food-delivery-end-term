package com.fooddelivery.identity.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.identity.application.UserService;
import com.fooddelivery.identity.web.dto.UpdateProfileRequest;
import com.fooddelivery.identity.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Все эндпоинты здесь требуют токен (см. SecurityConfig: anyRequest().authenticated()).
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    // @AuthenticationPrincipal Jwt — уже проверенный токен текущего запроса.
    // id берём ТОЛЬКО из токена, а не из URL: так пользователь не может прочитать чужой профиль.
    @GetMapping("/me")
    public UserResponse getMe(@AuthenticationPrincipal Jwt jwt) {
        UUID currentUserId = CurrentUser.from(jwt).id();
        return userMapper.toResponse(userService.getById(currentUserId));
    }

    @PutMapping("/me")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateProfileRequest request) {
        UUID currentUserId = CurrentUser.from(jwt).id();
        return userMapper.toResponse(userService.updateProfile(currentUserId, request.fullName(), request.phone()));
    }

    // Только ADMIN. Другой роли → 403 (через SecurityErrorHandler)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getById(@PathVariable UUID id) {
        return userMapper.toResponse(userService.getById(id));
    }
}
