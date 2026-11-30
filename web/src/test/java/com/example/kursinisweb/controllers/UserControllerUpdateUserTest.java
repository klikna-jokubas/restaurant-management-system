package com.example.kursinisweb.controllers;

import com.example.kursinisweb.model.*;
import com.example.kursinisweb.repo.BasicUserRepo;
import com.example.kursinisweb.repo.RestaurantRepo;
import com.example.kursinisweb.repo.UserRepo;
import com.example.kursinisweb.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Užfiksuoja UserController.updateUser() elgseną prieš pertvarkymą. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserControllerUpdateUserTest {

    @Mock UserRepo userRepo;
    @Mock RestaurantRepo restaurantRepo;
    @Mock BasicUserRepo basicUserRepo;
    @InjectMocks UserController controller;

    @BeforeEach
    void saveReturnsSameObject() {
        when(userRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private Map<String, Object> data(Object id) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        return data;
    }

    private BasicUser existingBasicUser() {
        BasicUser user = new BasicUser();
        user.setId(5);
        user.setName("Senas");
        user.setSurname("Senaitis");
        user.setPhoneNumber("111");
        user.setPassword("senas-hash");
        user.setAddress("Sena g. 1");
        when(userRepo.findById(5)).thenReturn(Optional.of(user));
        return user;
    }

    @Test
    void updatesNameSurnameAndPhone() {
        BasicUser user = existingBasicUser();
        Map<String, Object> data = data(5);
        data.put("name", "Jonas");
        data.put("surname", "Jonaitis");
        data.put("phoneNumber", "+370");

        User result = controller.updateUser(data);

        assertSame(user, result);
        assertEquals("Jonas", result.getName());
        assertEquals("Jonaitis", result.getSurname());
        assertEquals("+370", result.getPhoneNumber());
        verify(userRepo).save(user);
    }

    @Test
    void idCanBeGivenAsText() {
        BasicUser user = existingBasicUser();
        assertSame(user, controller.updateUser(data("5")));
    }

    @Test
    void missingFieldsStayUnchanged() {
        existingBasicUser();

        User result = controller.updateUser(data(5));

        assertEquals("Senas", result.getName());
        assertEquals("Senaitis", result.getSurname());
        assertEquals("111", result.getPhoneNumber());
        assertEquals("senas-hash", result.getPassword());
    }

    @Test
    void newPasswordIsHashed() {
        existingBasicUser();
        Map<String, Object> data = data(5);
        data.put("password", "naujas123");

        User result = controller.updateUser(data);

        assertNotEquals("naujas123", result.getPassword());
        assertTrue(PasswordUtil.checkPassword("naujas123", result.getPassword()));
    }

    @Test
    void blankOrNullPasswordIsIgnored() {
        existingBasicUser();
        Map<String, Object> blank = data(5);
        blank.put("password", "   ");
        assertEquals("senas-hash", controller.updateUser(blank).getPassword());

        Map<String, Object> nullPassword = data(5);
        nullPassword.put("password", null);
        assertEquals("senas-hash", controller.updateUser(nullPassword).getPassword());
    }

    @Test
    void basicUserAddressIsUpdated() {
        existingBasicUser();
        Map<String, Object> data = data(5);
        data.put("address", "Nauja g. 2");

        BasicUser result = (BasicUser) controller.updateUser(data);

        assertEquals("Nauja g. 2", result.getAddress());
    }

    @Test
    void driverGetsAddressAndVehicleType() {
        Driver driver = new Driver();
        driver.setId(7);
        when(userRepo.findById(7)).thenReturn(Optional.of(driver));
        Map<String, Object> data = data(7);
        data.put("address", "Vairuotojų g. 3");
        data.put("vehicleType", "CAR");

        Driver result = (Driver) controller.updateUser(data);

        assertEquals("Vairuotojų g. 3", result.getAddress());
        assertEquals(VehicleType.CAR, result.getVehicleType());
    }

    @Test
    void plainUserIgnoresTypeSpecificFields() {
        User user = new User();
        user.setId(9);
        when(userRepo.findById(9)).thenReturn(Optional.of(user));
        Map<String, Object> data = data(9);
        data.put("address", "Niekur");
        data.put("vehicleType", "CAR");

        assertDoesNotThrow(() -> controller.updateUser(data));
        verify(userRepo).save(user);
    }

    @Test
    void unknownUserThrows() {
        when(userRepo.findById(99)).thenReturn(Optional.empty());

        RuntimeException e = assertThrows(RuntimeException.class, () -> controller.updateUser(data(99)));
        assertEquals("User not found", e.getMessage());
    }
}