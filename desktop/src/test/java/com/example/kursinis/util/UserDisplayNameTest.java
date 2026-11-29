package com.example.kursinis.util;

import com.example.kursinis.model.BasicUser;
import com.example.kursinis.model.Restaurant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserDisplayNameTest {

    private static BasicUser user(String type, String login, String name, String surname) {
        BasicUser user = new BasicUser();
        user.setUserType(type);
        user.setLogin(login);
        user.setName(name);
        user.setSurname(surname);
        return user;
    }

    @Test
    void clientIsShownByNameAndSurname() {
        assertEquals("Ona Onaitė", UserDisplayName.of(user("client", "ona", "Ona", "Onaitė")));
    }

    @Test
    void driverIsShownWithPrefixAndLogin() {
        assertEquals("Vairuotojas jonas", UserDisplayName.of(user("driver", "jonas", "Jonas", "J")));
    }

    @Test
    void restaurantIsShownByName() {
        Restaurant restaurant = new Restaurant();
        restaurant.setLogin("pica1");
        restaurant.setName("Picerija");
        assertEquals("Picerija", UserDisplayName.of(restaurant));
    }

    @Test
    void restaurantTypeWithoutRestaurantObjectFallsBackToLogin() {
        assertEquals("fake", UserDisplayName.of(user("restaurant", "fake", "A", "B")));
    }

    @Test
    void blankNameFallsBackToLogin() {
        Restaurant restaurant = new Restaurant();
        restaurant.setLogin("pica1");
        restaurant.setName(" ");
        assertEquals("pica1", UserDisplayName.of(restaurant));
    }

    @Test
    void unknownOrMissingTypeIsShownByLogin() {
        assertEquals("admin", UserDisplayName.of(user("admin", "admin", "A", "B")));
        assertEquals("nera", UserDisplayName.of(user(null, "nera", "A", "B")));
    }
}