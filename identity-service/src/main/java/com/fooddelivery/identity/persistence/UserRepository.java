package com.fooddelivery.identity.persistence;

import com.fooddelivery.identity.domain.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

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

    /**
     * То же, что findById, но при коммите version пользователя увеличится ВСЕГДА,
     * даже если поля самого User не менялись (менялись только его адреса).
     * Зачем: два параллельных запроса "добавить адрес" у пользователя с 4 адресами
     * оба увидят 4 < 5. Без этого оба бы прошли (получилось бы 6 адресов).
     * С этим второй коммит увидит, что version уже другая → OptimisticLockingFailureException → 409.
     * (Слово "ForUpdate" между find и By Spring Data игнорирует, запрос тот же: WHERE id = ?)
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    Optional<User> findForUpdateById(UUID id);
}
