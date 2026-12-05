package com.fooddelivery.identity.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Правило адресов в агрегате User. Чистый юнит-тест: без Spring и без БД.
 */
class UserAddressesTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(new Email("customer@food.local"), "hash", "Customer", null, Role.CUSTOMER);
    }

    // В реальности id адресу выставляет Hibernate при сохранении; в юнит-тесте ставим сами
    private Address add(String label) {
        Address address = user.addAddress(label, "Astana", "Kabanbay Batyr", "53", null);
        ReflectionTestUtils.setField(address, "id", UUID.randomUUID());
        return address;
    }

    private long defaultCount() {
        return user.getAddresses().stream().filter(Address::isDefault).count();
    }

    @Test
    void firstAddressBecomesDefault() {
        Address home = add("Home");

        assertThat(home.isDefault()).isTrue();
    }

    @Test
    void nextAddressesAreNotDefault() {
        add("Home");
        Address work = add("Work");

        assertThat(work.isDefault()).isFalse();
        assertThat(defaultCount()).isEqualTo(1);
    }

    @Test
    void cannotAddMoreThanFiveAddresses() {
        for (int i = 1; i <= User.MAX_ADDRESSES; i++) {
            add("Address " + i);
        }

        assertThatThrownBy(() -> add("Sixth"))
                .isInstanceOf(AddressLimitExceededException.class);
        assertThat(user.getAddresses()).hasSize(5);
    }

    @Test
    void makeDefaultMovesFlagFromOldDefault() {
        Address home = add("Home");
        Address work = add("Work");

        user.makeDefault(work.getId());

        assertThat(work.isDefault()).isTrue();
        assertThat(home.isDefault()).isFalse();
        assertThat(defaultCount()).isEqualTo(1);
    }

    @Test
    void removingDefaultMakesEarliestRemainingAddressDefault() {
        Address home = add("Home");
        Address work = add("Work");
        Address gym = add("Gym");

        user.removeAddress(home.getId());

        assertThat(work.isDefault()).isTrue(); // Work добавлен раньше, чем Gym
        assertThat(gym.isDefault()).isFalse();
        assertThat(user.getAddresses()).containsExactly(work, gym);
    }

    @Test
    void removingNonDefaultKeepsCurrentDefault() {
        Address home = add("Home");
        Address work = add("Work");

        user.removeAddress(work.getId());

        assertThat(home.isDefault()).isTrue();
        assertThat(user.getAddresses()).containsExactly(home);
    }

    @Test
    void removingLastAddressLeavesNoAddresses() {
        Address home = add("Home");

        user.removeAddress(home.getId());

        assertThat(user.getAddresses()).isEmpty();
    }

    @Test
    void foreignAddressIdIsNotFound() {
        add("Home");
        UUID foreignId = UUID.randomUUID(); // адрес другого пользователя (или несуществующий)

        assertThatThrownBy(() -> user.makeDefault(foreignId)).isInstanceOf(AddressNotFoundException.class);
        assertThatThrownBy(() -> user.removeAddress(foreignId)).isInstanceOf(AddressNotFoundException.class);
        assertThatThrownBy(() -> user.updateAddress(foreignId, "X", "X", "X", "1", null))
                .isInstanceOf(AddressNotFoundException.class);
        assertThat(defaultCount()).isEqualTo(1); // ничего не сломалось
    }

    @Test
    void updateAddressKeepsDefaultFlag() {
        Address home = add("Home");

        user.updateAddress(home.getId(), "New Home", "Almaty", "Abay", "10", "5");

        assertThat(home.getLabel()).isEqualTo("New Home");
        assertThat(home.getCity()).isEqualTo("Almaty");
        assertThat(home.isDefault()).isTrue();
    }
}
