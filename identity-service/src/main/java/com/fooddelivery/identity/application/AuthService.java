package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Регистрация и логин.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional
    public User register(String email, String password, String fullName, String phone, Role role) {
        // ADMIN нельзя зарегистрировать через API, он есть только в seed-миграции
        if (role == Role.ADMIN) {
            throw new IllegalArgumentException("Role ADMIN cannot be registered");
        }

        Email normalizedEmail = new Email(email);
        if (userRepository.existsByEmail(normalizedEmail.value())) {
            throw new EmailAlreadyUsedException(normalizedEmail.value());
        }

        User user = new User(normalizedEmail, passwordEncoder.encode(password), fullName, phone, role);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public IssuedToken login(String email, String password) {
        User user = userRepository.findByEmail(new Email(email).value())
                .orElseThrow(InvalidCredentialsException::new);

        // passwordEncoder.matches сам достаёт соль из хеша и сравнивает
        if (!user.isEnabled() || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return tokenService.issueAccessToken(user);
    }
}
