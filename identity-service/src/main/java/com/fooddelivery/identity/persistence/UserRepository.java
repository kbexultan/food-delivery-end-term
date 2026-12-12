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

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    Optional<User> findForUpdateById(UUID id);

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
