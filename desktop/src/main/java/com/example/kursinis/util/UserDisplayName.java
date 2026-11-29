package com.example.kursinis.util;

import com.example.kursinis.model.BasicUser;
import com.example.kursinis.model.Restaurant;

import java.util.Objects;

public final class UserDisplayName {

    private UserDisplayName() {
    }

    public static String of(BasicUser user) {
        String name = switch (Objects.toString(user.getUserType(), "")) {
            case "restaurant" -> user instanceof Restaurant restaurant ? restaurant.getName() : user.getLogin();
            case "driver" -> "Vairuotojas " + user.getLogin();
            case "client" -> user.getName() + " " + user.getSurname();
            default -> user.getLogin();
        };
        return (name == null || name.isBlank()) ? user.getLogin() : name;
    }
}