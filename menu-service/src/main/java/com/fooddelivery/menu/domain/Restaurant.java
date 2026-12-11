// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** Ресторан. Владелец (ownerId) — пользователь identity-service с ролью RESTAURANT_OWNER. */
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected Restaurant() {
    }

    public Restaurant(UUID ownerId, String name, String address) {
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.createdAt = Instant.now();
    }

    public boolean isOwnedBy(UUID userId) {
        return ownerId.equals(userId);
    }

    public void update(String name, String address) {
        this.name = name;
        this.address = address;
    }

    public Long getId() { return id; }
    public UUID getOwnerId() { return ownerId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Instant getCreatedAt() { return createdAt; }
}
