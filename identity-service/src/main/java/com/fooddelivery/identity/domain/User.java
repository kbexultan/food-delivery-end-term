package com.fooddelivery.identity.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Агрегат "Пользователь". Адреса (Address) живут только внутри пользователя:
 * добавлять/удалять их будем через методы User, а не напрямую.
 */
@Entity
@Table(name = "users") // "user" — зарезервированное слово в PostgreSQL
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Оптимистическая блокировка: если два запроса меняют одного пользователя одновременно,
    // второй получит ошибку, а не молча перезапишет данные первого.
    @Version
    private Long version;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<Address> addresses = new ArrayList<>();

    // Нужен JPA (Hibernate создаёт объект через пустой конструктор). Снаружи не используем.
    protected User() {
    }

    public User(Email email, String passwordHash, String fullName, String phone, Role role) {
        this.email = email.value();
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
        this.enabled = true;
        this.createdAt = Instant.now();
    }

    // Пользователь меняет только имя и телефон. Email и роль так не меняются.
    public void updateProfile(String fullName, String phone) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name must not be empty");
        }
        this.fullName = fullName;
        this.phone = phone;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public Role getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getVersion() {
        return version;
    }

    // Снаружи список только для чтения — менять адреса можно только через методы агрегата
    public List<Address> getAddresses() {
        return Collections.unmodifiableList(addresses);
    }
}
