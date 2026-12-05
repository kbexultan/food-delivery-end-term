package com.fooddelivery.common.security;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtPropertiesTest {

    private static final String LONG_ENOUGH = "0123456789abcdef0123456789abcdef"; // ровно 32 байта

    @Test
    void rejectsSecretShorterThan32Bytes() {
        assertThatThrownBy(() -> new JwtProperties("too-short", "food-delivery", Duration.ofMinutes(15)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("32 bytes");
    }

    @Test
    void rejectsEmptyIssuer() {
        assertThatThrownBy(() -> new JwtProperties(LONG_ENOUGH, " ", Duration.ofMinutes(15)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void toStringDoesNotLeakSecret() {
        JwtProperties properties = new JwtProperties(LONG_ENOUGH, "food-delivery", Duration.ofMinutes(15));

        assertThat(properties.toString()).doesNotContain(LONG_ENOUGH).contains("***");
    }
}
