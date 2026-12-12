package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Address;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AddressService {

    private final UserRepository userRepository;

    public AddressService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Address> getAddresses(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return List.copyOf(user.getAddresses());
    }

    @Transactional
    public Address addAddress(UUID userId, String label, String city, String street,
                              String building, String apartment) {
        User user = loadUserForUpdate(userId);
        Address address = user.addAddress(label, city, street, building, apartment);
        userRepository.flush();
        return address;
    }

    @Transactional
    public Address updateAddress(UUID userId, UUID addressId, String label, String city, String street,
                                 String building, String apartment) {
        return loadUserForUpdate(userId).updateAddress(addressId, label, city, street, building, apartment);
    }

    @Transactional
    public Address makeDefault(UUID userId, UUID addressId) {
        return loadUserForUpdate(userId).makeDefault(addressId);
    }

    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        loadUserForUpdate(userId).removeAddress(addressId);
    }

    private User loadUserForUpdate(UUID userId) {
        return userRepository.findForUpdateById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
