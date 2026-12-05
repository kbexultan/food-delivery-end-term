package com.fooddelivery.identity.web;

import com.fooddelivery.identity.application.IssuedToken;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.web.dto.TokenResponse;
import com.fooddelivery.identity.web.dto.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Ручной маппер: сущность → DTO. Благодаря нему сущности не уходят наружу в JSON.
 */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt());
    }

    public TokenResponse toResponse(IssuedToken token) {
        return new TokenResponse(token.accessToken(), "Bearer", token.expiresInSeconds());
    }
}
