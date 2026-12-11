// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order.web;

import com.fooddelivery.common.test.TestUsers;
import com.fooddelivery.order.application.CreateOrderCommand;
import com.fooddelivery.order.application.OrderNotFoundException;
import com.fooddelivery.order.application.OrderService;
import com.fooddelivery.order.config.SecurityConfig;
import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderItem;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Web-слой + security: статусы 201/400/401/403/404 без БД и Kafka (OrderService — мок). */
@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class OrderControllerTest {

    private static final String VALID_BODY = """
            {"restaurantId": 1, "items": [{"menuItemId": 1, "name": "Burger", "unitPrice": 5.00, "quantity": 2}]}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OrderService orderService;

    private final UUID customerId = UUID.randomUUID();

    private Order sampleOrder() {
        return Order.create(customerId, 1L, List.of(new OrderItem(1L, "Burger", new BigDecimal("5.00"), 2)));
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerCannotCreateOrder() throws Exception {
        mockMvc.perform(post("/api/v1/orders").with(TestUsers.owner(UUID.randomUUID()))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void customerCreatesOrder201WithLocation() throws Exception {
        Order order = sampleOrder();
        when(orderService.create(eq(customerId), any(CreateOrderCommand.class))).thenReturn(order);

        mockMvc.perform(post("/api/v1/orders").with(TestUsers.customer(customerId))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/orders/" + order.getId()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(10.00));

        // customerId взят из токена, а не из тела запроса
        verify(orderService).create(eq(customerId), any(CreateOrderCommand.class));
    }

    @Test
    void emptyItemsReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/orders").with(TestUsers.customer(customerId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"restaurantId\": 1, \"items\": []}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.items").exists());
    }

    @Test
    void customerCannotCompleteOrder() throws Exception {
        mockMvc.perform(post("/api/v1/orders/" + UUID.randomUUID() + "/complete").with(TestUsers.customer(customerId)))
                .andExpect(status().isForbidden());
        verifyNoInteractions(orderService);
    }

    @Test
    void foreignOrderReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(orderService.get(eq(id), any())).thenThrow(new OrderNotFoundException(id));

        mockMvc.perform(get("/api/v1/orders/" + id).with(TestUsers.customer(customerId)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void myOrdersReturnsPage() throws Exception {
        when(orderService.customerOrders(eq(customerId), any())).thenReturn(new PageImpl<>(List.of(sampleOrder())));

        mockMvc.perform(get("/api/v1/orders/my").with(TestUsers.customer(customerId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }
}
