// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void getById_unknownUser_throwsNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(id)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void updateProfile_changesNameAndPhone() {
        UUID id = UUID.randomUUID();
        User user = new User(new Email("c@food.local"), "hash", "Old Name", null, Role.CUSTOMER);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        User updated = userService.updateProfile(id, "New Name", "+77001112233");

        assertThat(updated.getFullName()).isEqualTo("New Name");
        assertThat(updated.getPhone()).isEqualTo("+77001112233");
    }

    @Test
    void search_buildsLowercaseLikePattern() {
        when(userRepository.search(any(), any(), any(), any())).thenReturn(Page.empty());
        PageRequest page = PageRequest.of(0, 20, Sort.by("email"));

        userService.search(Role.CUSTOMER, "  Food ", null, page);

        verify(userRepository).search(Role.CUSTOMER, null, "%food%", page);
    }

    @Test
    void search_withoutEmailMatchesEverything() {
        when(userRepository.search(any(), any(), any(), any())).thenReturn(Page.empty());
        PageRequest page = PageRequest.of(0, 20);

        userService.search(null, null, true, page);

        verify(userRepository).search(null, true, "%", page);
    }

    @Test
    void search_bySecretFieldIsRejected() {
        PageRequest page = PageRequest.of(0, 20, Sort.by("passwordHash"));

        assertThatThrownBy(() -> userService.search(null, null, null, page))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(userRepository);
    }
}
