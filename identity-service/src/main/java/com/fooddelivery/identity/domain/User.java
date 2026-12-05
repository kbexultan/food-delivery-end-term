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
 * добавлять/менять/удалять их можно только через методы User, а не напрямую.
 *
 * Правила адресов (проверяет сам агрегат):
 * - максимум 5 адресов;
 * - если адреса есть, ровно один из них default:
 *   первый добавленный становится default; makeDefault переносит флаг;
 *   при удалении default-адреса default становится самый ранний из оставшихся.
 */
@Entity
@Table(name = "users") // "user" — зарезервированное слово в PostgreSQL
public class User {

    public static final int MAX_ADDRESSES = 5;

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

    // ---------- Адреса ----------

    public Address addAddress(String label, String city, String street, String building, String apartment) {
        if (addresses.size() >= MAX_ADDRESSES) {
            throw new AddressLimitExceededException(MAX_ADDRESSES);
        }
        Address address = new Address(this, label, city, street, building, apartment);
        if (addresses.isEmpty()) {
            address.markDefault(); // первый адрес автоматически default
        }
        addresses.add(address);
        return address;
    }

    public Address updateAddress(UUID addressId, String label, String city, String street,
                                 String building, String apartment) {
        Address address = findAddress(addressId);
        address.update(label, city, street, building, apartment);
        return address;
    }

    public Address makeDefault(UUID addressId) {
        Address newDefault = findAddress(addressId); // сначала ищем: чужой id → исключение, ничего не меняем
        for (Address address : addresses) {
            address.unmarkDefault();
        }
        newDefault.markDefault();
        return newDefault;
    }

    public void removeAddress(UUID addressId) {
        Address removed = findAddress(addressId);
        addresses.remove(removed); // orphanRemoval = true → Hibernate удалит строку из БД
        if (removed.isDefault() && !addresses.isEmpty()) {
            addresses.get(0).markDefault(); // список отсортирован по createdAt → это самый ранний адрес
        }
    }

    // Ищем только среди СВОИХ адресов. Так правило владения выполняется автоматически.
    public Address findAddress(UUID addressId) {
        for (Address address : addresses) {
            if (addressId.equals(address.getId())) {
                return address;
            }
        }
        throw new AddressNotFoundException(addressId);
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
