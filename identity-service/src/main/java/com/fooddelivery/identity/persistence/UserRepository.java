// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.persistence;

import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.domain.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    /**
     * ADMIN-поиск. Фильтр = null → условие не применяется ("(:role IS NULL OR ...)").
     * emailPattern — всегда строка: "%" (без фильтра) или "%часть%".
     * Spring Data сам добавит ORDER BY и LIMIT/OFFSET из Pageable, а countQuery посчитает totalElements.
     */
    @Query(value = """
            SELECT new com.fooddelivery.identity.persistence.UserSummary(
                   u.id, u.email, u.fullName, u.role, u.enabled, u.createdAt)
            FROM User u
            WHERE (:role IS NULL OR u.role = :role)
              AND (:enabled IS NULL OR u.enabled = :enabled)
              AND u.email LIKE :emailPattern
            """,
            countQuery = """
            SELECT count(u) FROM User u
            WHERE (:role IS NULL OR u.role = :role)
              AND (:enabled IS NULL OR u.enabled = :enabled)
              AND u.email LIKE :emailPattern
            """)
    Page<UserSummary> search(@Param("role") Role role,
                             @Param("enabled") Boolean enabled,
                             @Param("emailPattern") String emailPattern,
                             Pageable pageable);
}
