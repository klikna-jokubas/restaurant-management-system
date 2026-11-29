package com.example.kursinis.fxControllers;

import com.example.kursinis.model.BasicUser;
import com.example.kursinis.model.Restaurant;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.example.kursinis.fxControllers.MainFormTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

/** Užfiksuoja MainForm.applyPermissions() elgseną prieš pertvarkymą. */
class MainFormPermissionsTest {

    private static final List<String> CUISINE_BUTTONS =
            List.of("btnAddCuisine", "btnEditCuisine", "btnDeleteCuisine");
    private static final List<String> ADMIN_ONLY_TABS =
            List.of("tabRatings", "tabUsers", "tabRestaurants", "tabDrivers");
    private static final List<String> ADMIN_ONLY_BUTTONS =
            List.of("btnAddRestaurant", "btnDeleteRestaurant");

    private MainForm form;

    @BeforeAll
    static void startFx() {
        startJavaFx();
    }

    @BeforeEach
    void setUp() {
        form = newMainFormWithControls();
    }

    private void applyPermissionsFor(BasicUser user) {
        set(form, "loggedInUser", user);
        call(form, "applyPermissions");
    }

    private boolean buttonDisabled(String name) {
        return MainFormTestSupport.<Button>get(form, name).isDisable();
    }

    private boolean tabDisabled(String name) {
        return MainFormTestSupport.<Tab>get(form, name).isDisable();
    }

    private static BasicUser user(String type, boolean admin) {
        BasicUser user = new BasicUser();
        user.setUserType(type);
        user.setAdmin(admin);
        return user;
    }

    @Test
    void noLoggedInUserLeavesEverythingEnabled() {
        applyPermissionsFor(null);

        CUISINE_BUTTONS.forEach(b -> assertFalse(buttonDisabled(b), b));
        ADMIN_ONLY_BUTTONS.forEach(b -> assertFalse(buttonDisabled(b), b));
        ADMIN_ONLY_TABS.forEach(t -> assertFalse(tabDisabled(t), t));
        assertFalse(buttonDisabled("btnEditRestaurant"));
        assertFalse(tabDisabled("tabCuisines"));
    }

    @Test
    void adminHasAccessToEverything() {
        applyPermissionsFor(user("client", true));

        CUISINE_BUTTONS.forEach(b -> assertFalse(buttonDisabled(b), b));
        ADMIN_ONLY_BUTTONS.forEach(b -> assertFalse(buttonDisabled(b), b));
        ADMIN_ONLY_TABS.forEach(t -> assertFalse(tabDisabled(t), t));
        assertFalse(buttonDisabled("btnEditRestaurant"));
        assertFalse(tabDisabled("tabCuisines"));
    }

    @Test
    void restaurantCanManageCuisinesAndEditRestaurantOnly() {
        applyPermissionsFor(new Restaurant());

        CUISINE_BUTTONS.forEach(b -> assertFalse(buttonDisabled(b), b));
        assertFalse(tabDisabled("tabCuisines"));
        assertFalse(buttonDisabled("btnEditRestaurant"));

        ADMIN_ONLY_BUTTONS.forEach(b -> assertTrue(buttonDisabled(b), b));
        ADMIN_ONLY_TABS.forEach(t -> assertTrue(tabDisabled(t), t));
    }

    @Test
    void clientHasNoManagementAccess() {
        applyPermissionsFor(user("client", false));

        CUISINE_BUTTONS.forEach(b -> assertTrue(buttonDisabled(b), b));
        ADMIN_ONLY_BUTTONS.forEach(b -> assertTrue(buttonDisabled(b), b));
        ADMIN_ONLY_TABS.forEach(t -> assertTrue(tabDisabled(t), t));
        assertTrue(buttonDisabled("btnEditRestaurant"));
        assertTrue(tabDisabled("tabCuisines"));
    }

    @Test
    void driverHasNoManagementAccess() {
        applyPermissionsFor(user("driver", false));

        CUISINE_BUTTONS.forEach(b -> assertTrue(buttonDisabled(b), b));
        ADMIN_ONLY_TABS.forEach(t -> assertTrue(tabDisabled(t), t));
        assertTrue(tabDisabled("tabCuisines"));
    }

    @Test
    void missingControlsAreSkippedWithoutErrors() {
        List.of("btnAddCuisine", "btnEditCuisine", "btnDeleteCuisine",
                        "btnAddRestaurant", "btnEditRestaurant", "btnDeleteRestaurant",
                        "tabRatings", "tabUsers", "tabRestaurants", "tabDrivers", "tabCuisines")
                .forEach(name -> set(form, name, null));

        assertDoesNotThrow(() -> applyPermissionsFor(new Restaurant()));
    }
}