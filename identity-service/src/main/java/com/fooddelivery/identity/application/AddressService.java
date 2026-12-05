package com.fooddelivery.identity.application;

import com.fooddelivery.identity.domain.Address;
import com.fooddelivery.identity.domain.User;
import com.fooddelivery.identity.persistence.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Адреса текущего пользователя. Сервис только загружает агрегат User и вызывает его методы;
 * сами правила (лимит 5, ровно один default, поиск только среди своих) живут в User.
 */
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
        // addresses — LAZY-коллекция. List.copyOf загружает её здесь, внутри транзакции,
        // иначе в контроллере (после закрытия транзакции) была бы LazyInitializationException
        return List.copyOf(user.getAddresses());
    }

    @Transactional
    public Address addAddress(UUID userId, String label, String city, String street,
                              String building, String apartment) {
        User user = loadUserForUpdate(userId);
        Address address = user.addAddress(label, city, street, building, apartment);
        // id нового адреса Hibernate генерирует при flush (INSERT). Он нужен сразу для заголовка Location,
        // поэтому отправляем изменения в БД сейчас, не дожидаясь коммита.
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

    // save() нигде не нужен: User загружен в транзакции, Hibernate сам сохранит изменения при коммите.
    // findForUpdateById увеличит version пользователя → защита от параллельных изменений (см. UserRepository)
    private User loadUserForUpdate(UUID userId) {
        return userRepository.findForUpdateById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
