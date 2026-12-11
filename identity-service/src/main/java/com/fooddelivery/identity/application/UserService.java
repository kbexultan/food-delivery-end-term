// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import com.fooddelivery.identity.persistence.UserSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Профиль пользователя.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    // По каким полям можно сортировать. Всё остальное → 400 (иначе ?sort=passwordHash или опечатка
    // уходили бы прямо в ORDER BY запроса и давали 500)
    private static final Set<String> SORTABLE = Set.of("email", "fullName", "role", "createdAt");

    @Transactional(readOnly = true)
    public Page<UserSummary> search(Role role, String email, Boolean enabled, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new IllegalArgumentException("Cannot sort by '" + order.getProperty() + "', allowed: " + SORTABLE);
            }
        }
        // email в БД хранится в нижнем регистре (value object Email), поэтому ищем тоже в нижнем
        String emailPattern = (email == null || email.isBlank())
                ? "%"
                : "%" + email.trim().toLowerCase(Locale.ROOT) + "%";
        return userRepository.search(role, enabled, emailPattern, pageable);
    }

    @Transactional
    public User updateProfile(UUID id, String fullName, String phone) {
        User user = getById(id);
        user.updateProfile(fullName, phone);
        // save() не нужен: объект загружен в этой транзакции, Hibernate сам заметит изменения
        // (dirty checking) и сделает UPDATE при коммите. @Version при этом увеличится.
        return user;
    }
}
