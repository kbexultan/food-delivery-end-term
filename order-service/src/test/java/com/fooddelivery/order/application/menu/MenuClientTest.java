package com.fooddelivery.order.application.menu;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fooddelivery.order.application.MenuUnavailableException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

class MenuClientTest {

    private MenuApi api;
    private MenuClient client;
    private final MenuItemInfo item = new MenuItemInfo(1L, 10L, "Burger", new BigDecimal("5.00"), true);

    @BeforeEach
    void setUp() {
        api = mock(MenuApi.class);
        client = new MenuClient(api);
    }

    @Test
    void returnsMenuData() {
        when(api.menuItem(1L)).thenReturn(item);
        assertThat(client.menuItem(1L)).contains(item);
    }

    @Test
    void notFoundIsEmptyNotFailure() {
        when(api.menuItem(9L)).thenThrow(HttpClientErrorException.create(HttpStatus.NOT_FOUND, "nf", null, null, null));
        assertThat(client.menuItem(9L)).isEmpty();
    }

    @Test
    void fallsBackToLastKnownDataWhenMenuIsDown() {
        when(api.menuItem(1L)).thenReturn(item).thenThrow(new ResourceAccessException("read timeout"));
        client.menuItem(1L);
        assertThat(client.menuItem(1L)).contains(item);
    }

    @Test
    void throws503ExceptionWhenDownAndNoCache() {
        when(api.menuItem(2L)).thenThrow(new ResourceAccessException("connect timeout"));
        assertThatThrownBy(() -> client.menuItem(2L)).isInstanceOf(MenuUnavailableException.class);
    }
}
