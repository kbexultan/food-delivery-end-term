// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.test.TestUsers;
import com.fooddelivery.menu.application.RestaurantService;
import com.fooddelivery.menu.config.SecurityConfig;
import com.fooddelivery.menu.domain.Restaurant;
import com.fooddelivery.menu.domain.RestaurantNotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RestaurantController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class RestaurantControllerTest {

    private static final String BODY = "{\"name\": \"Pizza Place\", \"address\": \"Astana, Turan 1\"}";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RestaurantService restaurantService;

    private final UUID ownerId = UUID.randomUUID();

    private Restaurant restaurant() {
        Restaurant r = new Restaurant(ownerId, "Pizza Place", "Astana, Turan 1");
        ReflectionTestUtils.setField(r, "id", 5L);
        return r;
    }

    @Test
    void listWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/restaurants")).andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotCreateRestaurant() throws Exception {
        mockMvc.perform(post("/api/v1/restaurants").with(TestUsers.customer(UUID.randomUUID()))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
        verifyNoInteractions(restaurantService);
    }

    @Test
    void ownerCreatesRestaurant201() throws Exception {
        when(restaurantService.create(any(CurrentUser.class), eq("Pizza Place"), eq("Astana, Turan 1")))
                .thenReturn(restaurant());

        mockMvc.perform(post("/api/v1/restaurants").with(TestUsers.owner(ownerId))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/restaurants/5"))
                .andExpect(jsonPath("$.ownerId").value(ownerId.toString()));
    }

    @Test
    void blankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/restaurants").with(TestUsers.owner(ownerId))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\": \"\", \"address\": \"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void foreignOwnerUpdateReturns403() throws Exception {
        when(restaurantService.update(eq(5L), any(), any(), any()))
                .thenThrow(new AccessDeniedException("You can manage only your own restaurant"));

        mockMvc.perform(put("/api/v1/restaurants/5").with(TestUsers.owner(UUID.randomUUID()))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void unknownRestaurantReturns404() throws Exception {
        when(restaurantService.get(99L)).thenThrow(new RestaurantNotFoundException(99L));

        mockMvc.perform(get("/api/v1/restaurants/99").with(TestUsers.customer(UUID.randomUUID())))
                .andExpect(status().isNotFound());
    }
}
