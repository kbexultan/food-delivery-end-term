package com.fooddelivery.identity.persistence;

import com.fooddelivery.identity.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий агрегата User. Spring Data сам генерирует реализацию по имени метода:
 * findByEmail -> SELECT ... FROM users WHERE email = ?
 * Адреса сохраняются вместе с User (cascade), поэтому отдельный AddressRepository не нужен.
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
