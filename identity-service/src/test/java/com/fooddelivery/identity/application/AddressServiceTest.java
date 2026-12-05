package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Address;
import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    AddressService addressService;

    @Test
    void addAddress_addsToUserAndFlushes() {
        UUID userId = UUID.randomUUID();
        User user = new User(new Email("c@food.local"), "hash", "Customer", null, Role.CUSTOMER);
        when(userRepository.findForUpdateById(userId)).thenReturn(Optional.of(user));

        Address address = addressService.addAddress(userId, "Home", "Astana", "Abay", "1", null);

        assertThat(user.getAddresses()).containsExactly(address);
        assertThat(address.isDefault()).isTrue();
        verify(userRepository).flush(); // чтобы получить id для Location
    }

    @Test
    void unknownUser_throwsUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> addressService.getAddresses(userId)).isInstanceOf(UserNotFoundException.class);
    }
}
