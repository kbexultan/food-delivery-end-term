// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.web.PageResponse;
import com.fooddelivery.identity.application.UserService;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.persistence.UserSummary;
import com.fooddelivery.identity.web.dto.UpdateProfileRequest;
import com.fooddelivery.identity.web.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /**
     * Поиск пользователей (только ADMIN). Все фильтры необязательные:
     * /api/v1/users?role=CUSTOMER&email=food&enabled=true&page=0&size=20&sort=email,asc
     * Неверная роль (?role=KING) → 400 (Spring не смог преобразовать строку в enum Role).
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<UserSummary> search(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean enabled,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(userService.search(role, email, enabled, pageable), summary -> summary);
    }

    // Только ADMIN. Другой роли → 403 (через SecurityErrorHandler)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getById(@PathVariable UUID id) {
        return userMapper.toResponse(userService.getById(id));
    }
}
