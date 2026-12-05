package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тест без Spring и без БД: зависимости заменены моками Mockito.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    TokenService tokenService;

    @InjectMocks
    AuthService authService;

    @Test
    void register_savesUserWithHashedPasswordAndLowercaseEmail() {
        when(userRepository.existsByEmail("new@food.local")).thenReturn(false);
        when(passwordEncoder.encode("Secret123!")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = authService.register("New@Food.Local", "Secret123!", "New User", null, Role.CUSTOMER);

        assertThat(user.getEmail()).isEqualTo("new@food.local");
        assertThat(user.getPasswordHash()).isEqualTo("hashed");
        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(user.isEnabled()).isTrue();
    }

    @Test
    void register_whenEmailTaken_throwsEmailAlreadyUsed() {
        when(userRepository.existsByEmail("taken@food.local")).thenReturn(true);

        assertThatThrownBy(() -> authService.register("taken@food.local", "Secret123!", "X", null, Role.CUSTOMER))
                .isInstanceOf(EmailAlreadyUsedException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_adminRole_isRejected() {
        assertThatThrownBy(() -> authService.register("a@food.local", "Secret123!", "X", null, Role.ADMIN))
                .isInstanceOf(IllegalArgumentException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_withWrongPassword_throwsInvalidCredentials() {
        User user = new User(new Email("customer@food.local"), "hash", "Customer", null, Role.CUSTOMER);
        when(userRepository.findByEmail("customer@food.local")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("customer@food.local", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(tokenService, never()).issueAccessToken(any());
    }

    @Test
    void login_withUnknownEmail_throwsInvalidCredentials() {
        when(userRepository.findByEmail("nobody@food.local")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("nobody@food.local", "whatever"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void login_withCorrectPassword_returnsToken() {
        User user = new User(new Email("customer@food.local"), "hash", "Customer", null, Role.CUSTOMER);
        when(userRepository.findByEmail("customer@food.local")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("right", "hash")).thenReturn(true);
        when(tokenService.issueAccessToken(user)).thenReturn(new IssuedToken("jwt-token", 900));

        IssuedToken token = authService.login("Customer@Food.Local", "right");

        assertThat(token.accessToken()).isEqualTo("jwt-token");
        assertThat(token.expiresInSeconds()).isEqualTo(900);
    }
}
