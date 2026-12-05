package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public User updateProfile(UUID id, String fullName, String phone) {
        User user = getById(id);
        user.updateProfile(fullName, phone);
        // save() не нужен: объект загружен в этой транзакции, Hibernate сам заметит изменения
        // (dirty checking) и сделает UPDATE при коммите. @Version при этом увеличится.
        return user;
    }
}
