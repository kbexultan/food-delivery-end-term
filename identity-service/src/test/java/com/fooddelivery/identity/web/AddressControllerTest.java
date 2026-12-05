package com.fooddelivery.identity.web;

import com.fooddelivery.identity.application.AddressService;
import com.fooddelivery.identity.config.SecurityConfig;
import com.fooddelivery.identity.domain.Address;
import com.fooddelivery.identity.domain.AddressLimitExceededException;
import com.fooddelivery.identity.domain.AddressNotFoundException;
import com.fooddelivery.identity.domain.Email;
import com.fooddelivery.identity.domain.Role;
import com.fooddelivery.identity.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AddressController.class)
@Import({SecurityConfig.class, UserMapper.class})
@ActiveProfiles("test")
class AddressControllerTest {

    private static final String VALID_BODY = """
            {"label":"Home","city":"Astana","street":"Kabanbay Batyr","building":"53","apartment":"10"}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AddressService addressService;

    private final UUID userId = UUID.randomUUID();

    private JwtRequestPostProcessor asCustomer() {
        return jwt()
                .jwt(token -> token.subject(userId.toString()).claim("role", "CUSTOMER"))
                .authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
    }

    // Address создаётся только через User.addAddress — так и делаем в тесте
    private Address sampleAddress() {
        User user = new User(new Email("customer@food.local"), "hash", "Customer", null, Role.CUSTOMER);
        Address address = user.addAddress("Home", "Astana", "Kabanbay Batyr", "53", "10");
        ReflectionTestUtils.setField(address, "id", UUID.randomUUID());
        return address;
    }

    @Test
    void withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/users/me/addresses"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAddresses_returnsOwnAddresses() throws Exception {
        when(addressService.getAddresses(userId)).thenReturn(List.of(sampleAddress()));

        mockMvc.perform(get("/api/v1/users/me/addresses").with(asCustomer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].label").value("Home"))
                .andExpect(jsonPath("$[0].isDefault").value(true));
    }

    @Test
    void addAddress_returns201WithLocation() throws Exception {
        Address address = sampleAddress();
        when(addressService.addAddress(eq(userId), eq("Home"), eq("Astana"), eq("Kabanbay Batyr"), eq("53"), eq("10")))
                .thenReturn(address);

        mockMvc.perform(post("/api/v1/users/me/addresses").with(asCustomer())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/me/addresses/" + address.getId()))
                .andExpect(jsonPath("$.id").value(address.getId().toString()));
    }

    @Test
    void addAddress_withInvalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/users/me/addresses").with(asCustomer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"label":"","city":"Astana","street":"","building":"53"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.label").exists())
                .andExpect(jsonPath("$.errors.street").exists());
    }

    @Test
    void addAddress_overLimit_returns409() throws Exception {
        when(addressService.addAddress(eq(userId), any(), any(), any(), any(), any()))
                .thenThrow(new AddressLimitExceededException(User.MAX_ADDRESSES));

        mockMvc.perform(post("/api/v1/users/me/addresses").with(asCustomer())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteAddress_returns204() throws Exception {
        UUID addressId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/users/me/addresses/{id}", addressId).with(asCustomer()))
                .andExpect(status().isNoContent());

        verify(addressService).deleteAddress(userId, addressId);
    }

    @Test
    void foreignAddress_returns404() throws Exception {
        UUID foreignId = UUID.randomUUID();
        doThrow(new AddressNotFoundException(foreignId)).when(addressService).deleteAddress(userId, foreignId);

        mockMvc.perform(delete("/api/v1/users/me/addresses/{id}", foreignId).with(asCustomer()))
                .andExpect(status().isNotFound());
    }

    @Test
    void makeDefault_returnsAddress() throws Exception {
        Address address = sampleAddress();
        when(addressService.makeDefault(userId, address.getId())).thenReturn(address);

        mockMvc.perform(patch("/api/v1/users/me/addresses/{id}/default", address.getId()).with(asCustomer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isDefault").value(true));
    }
}
