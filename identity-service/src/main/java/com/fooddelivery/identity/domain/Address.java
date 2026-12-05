package com.fooddelivery.identity.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Адрес доставки. Часть агрегата User: отдельно от пользователя не создаётся.
 */
@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // LAZY: при загрузке адреса пользователь не подтягивается, пока он не понадобится
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String building;

    private String apartment;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Address() {
    }

    // Методы ниже package-private (без public): вызвать их может только User из того же пакета.
    // Поэтому правило "ровно один default" нельзя обойти, например, из контроллера.

    Address(User user, String label, String city, String street, String building, String apartment) {
        this.user = user;
        this.label = label;
        this.city = city;
        this.street = street;
        this.building = building;
        this.apartment = apartment;
        this.isDefault = false;
        this.createdAt = Instant.now();
    }

    void update(String label, String city, String street, String building, String apartment) {
        this.label = label;
        this.city = city;
        this.street = street;
        this.building = building;
        this.apartment = apartment;
    }

    void markDefault() {
        this.isDefault = true;
    }

    void unmarkDefault() {
        this.isDefault = false;
    }

    public UUID getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getCity() {
        return city;
    }

    public String getStreet() {
        return street;
    }

    public String getBuilding() {
        return building;
    }

    public String getApartment() {
        return apartment;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
