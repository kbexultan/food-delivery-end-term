package com.fooddelivery.order.persistence;

import com.fooddelivery.order.application.OrderSearchCriteria;
import com.fooddelivery.order.domain.Order;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class OrderSpecifications {

    private OrderSpecifications() {
    }

    public static Specification<Order> forCustomer(UUID customerId) {
        return (root, q, cb) -> cb.equal(root.get("customerId"), customerId);
    }

    public static Specification<Order> forRestaurantOwner(UUID ownerId) {
        return (root, q, cb) -> cb.equal(root.get("restaurantOwnerId"), ownerId);
    }

    public static Specification<Order> matching(OrderSearchCriteria c) {
        Specification<Order> spec = (root, q, cb) -> cb.conjunction();
        if (c.status() != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("status"), c.status()));
        }
        if (c.restaurantId() != null) {
            spec = spec.and((r, q, cb) -> cb.equal(r.get("restaurantId"), c.restaurantId()));
        }
        if (c.from() != null) {
            spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("createdAt"), c.from()));
        }
        if (c.to() != null) {
            spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("createdAt"), c.to()));
        }
        if (c.minTotal() != null) {
            spec = spec.and((r, q, cb) -> cb.greaterThanOrEqualTo(r.get("totalAmount"), c.minTotal()));
        }
        if (c.maxTotal() != null) {
            spec = spec.and((r, q, cb) -> cb.lessThanOrEqualTo(r.get("totalAmount"), c.maxTotal()));
        }
        return spec;
    }
}
