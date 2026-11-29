package com.example.kursinis.fxControllers;

import com.example.kursinis.model.*;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.example.kursinis.fxControllers.MainFormTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

/** Užfiksuoja MainForm.initialize() elgseną prieš pertvarkymą. */
class MainFormInitializeTest {

    private MainForm form;

    @BeforeAll
    static void startFx() {
        startJavaFx();
    }

    @BeforeEach
    void setUp() {
        form = newMainFormWithControls();
        form.initialize();
    }

    // ---------- Pagalbiniai objektai ----------

    private static BasicUser client(String login, String name, String surname) {
        BasicUser user = new BasicUser();
        user.setUserType("client");
        user.setLogin(login);
        user.setName(name);
        user.setSurname(surname);
        return user;
    }

    private static Restaurant restaurant(int id, String name) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(id);
        restaurant.setLogin("rest" + id);
        restaurant.setName(name);
        return restaurant;
    }

    private static Driver driver(String login) {
        Driver driver = new Driver();
        driver.setLogin(login);
        driver.setName("Jonas");
        return driver;
    }

    private static Review reviewFrom(BasicUser owner) {
        Review review = new Review();
        review.setCommentOwner(owner);
        review.setFeedbackUser(owner);
        return review;
    }

    /** Sąrašas perkrautas iš DB, jei jame nebeliko testo įdėto objekto. */
    private static boolean isReplaced(List<?> list, Object placeholder) {
        return list.stream().noneMatch(item -> item == placeholder);
    }

    // ---------- Lentelės ----------

    @Test
    void tablesAreBoundToFormLists() {
        for (String[] pair : new String[][]{
                {"orderTable", "orders"}, {"userTable", "users"},
                {"restaurantTable", "restaurants"}, {"driverTable", "drivers"},
                {"cuisineTable", "cuisines"}, {"reviewTable", "reviews"}}) {
            TableView<?> table = get(form, pair[0]);
            ObservableList<?> list = get(form, pair[1]);
            assertSame(list, table.getItems(), pair[0]);
        }
        TableView<?> ratingTable = get(form, "ratingTable");
        assertNotNull(ratingTable.getItems());
    }

    @Test
    void withoutLoggedInUserRoleBasedListsStayEmpty() {
        assertTrue(MainFormTestSupport.<ObservableList<?>>get(form, "orders").isEmpty());
        assertTrue(MainFormTestSupport.<ObservableList<?>>get(form, "restaurants").isEmpty());
        assertTrue(MainFormTestSupport.<ObservableList<?>>get(form, "reviews").isEmpty());
    }

    @Test
    void orderStatusFilterContainsAllStatuses() {
        ComboBox<OrderStatus> combo = get(form, "cmbFilterOrderStatus");
        assertEquals(List.of(OrderStatus.values()), combo.getItems());
    }

    // ---------- Užsakymai ----------

    @Test
    void orderColumnsShowOrderData() {
        FoodOrder order = new FoodOrder();
        order.setId(7);
        order.setName("Pica");
        order.setPrice(12.5);
        order.setBuyer(client("petras", "Petras", "P"));
        order.setRestaurant(restaurant(3, "Picerija"));
        order.setDriver(driver("drv"));
        order.setStatus(OrderStatus.MAKING);

        assertEquals(7, cellValue(form, "colOrderId", order));
        assertEquals("Pica", cellValue(form, "colOrderName", order));
        assertEquals(12.5, cellValue(form, "colOrderPrice", order));
        assertEquals("Petras", cellValue(form, "colOrderBuyer", order));
        assertEquals("Picerija", cellValue(form, "colOrderRestaurant", order));
        assertEquals("Jonas", cellValue(form, "colOrderDriver", order));
        assertEquals("MAKING", cellValue(form, "colOrderStatus", order));
    }

    @Test
    void orderColumnsShowEmptyTextForMissingRelations() {
        FoodOrder order = new FoodOrder();
        order.setPrice(1.0);
        order.setStatus(null);

        assertEquals("", cellValue(form, "colOrderBuyer", order));
        assertEquals("", cellValue(form, "colOrderRestaurant", order));
        assertEquals("", cellValue(form, "colOrderDriver", order));
        assertEquals("", cellValue(form, "colOrderStatus", order));
    }

    // ---------- Vartotojai, restoranai, vairuotojai ----------

    @Test
    void userColumnsShowUserData() {
        BasicUser user = client("ona", "Ona", "O");
        user.setId(4);
        user.setPhoneNumber("+370");

        assertEquals(4, cellValue(form, "colUserId", user));
        assertEquals("ona", cellValue(form, "colUserLogin", user));
        assertEquals("Ona", cellValue(form, "colUserName", user));
        assertEquals("+370", cellValue(form, "colUserPhone", user));
    }

    @Test
    void restaurantColumnsShowRestaurantData() {
        Restaurant restaurant = restaurant(1, "Kebabinė");
        restaurant.setAddress("Gedimino 1");
        restaurant.setPhoneNumber("8600");

        assertEquals("Kebabinė", cellValue(form, "colRestName", restaurant));
        assertEquals("Gedimino 1", cellValue(form, "colRestAddress", restaurant));
        assertEquals("8600", cellValue(form, "colRestPhone", restaurant));
    }

    @Test
    void driverColumnsShowDriverData() {
        Driver driver = driver("vair");
        driver.setId(9);
        driver.setPhoneNumber("8611");
        driver.setVehicleType(VehicleType.CAR);
        driver.setLicence("B");

        assertEquals(9, cellValue(form, "colDriverId", driver));
        assertEquals("vair", cellValue(form, "colDriverLogin", driver));
        assertEquals("Jonas", cellValue(form, "colDriverName", driver));
        assertEquals("8611", cellValue(form, "colDriverPhone", driver));
        assertEquals("CAR", cellValue(form, "colDriverVehicle", driver));
        assertEquals("B", cellValue(form, "colDriverLicence", driver));
    }

    @Test
    void driverColumnsShowEmptyTextForMissingValues() {
        Driver driver = driver("vair");

        assertEquals("", cellValue(form, "colDriverVehicle", driver));
        assertEquals("", cellValue(form, "colDriverLicence", driver));
    }

    // ---------- Patiekalai ----------

    @Test
    void cuisineColumnsShowCuisineData() {
        Cuisine cuisine = new Cuisine();
        cuisine.setName("Cepelinai");
        cuisine.setPrice(8.0);
        cuisine.setRestaurant(restaurant(2, "Lietuviška"));
        cuisine.setSpicy(true);
        cuisine.setVegan(false);
        cuisine.setDescription("Su spirgais");

        assertEquals("Cepelinai", cellValue(form, "colCuisineName", cuisine));
        assertEquals(8.0, cellValue(form, "colCuisinePrice", cuisine));
        assertEquals("Lietuviška", cellValue(form, "colCuisineRestaurant", cuisine));
        assertEquals("Taip", cellValue(form, "colCuisineSpicy", cuisine));
        assertEquals("Ne", cellValue(form, "colCuisineVegan", cuisine));
        assertEquals("Su spirgais", cellValue(form, "colCuisineDescription", cuisine));
    }

    @Test
    void cuisineColumnsUseDefaultsForMissingValues() {
        Cuisine cuisine = new Cuisine();
        cuisine.setVegan(true);

        assertEquals(0.0, cellValue(form, "colCuisinePrice", cuisine));
        assertEquals("", cellValue(form, "colCuisineRestaurant", cuisine));
        assertEquals("Ne", cellValue(form, "colCuisineSpicy", cuisine));
        assertEquals("Taip", cellValue(form, "colCuisineVegan", cuisine));
        assertEquals("", cellValue(form, "colCuisineDescription", cuisine));
    }

    // ---------- Atsiliepimai ----------

    @Test
    void reviewAuthorAndTargetNamesDependOnUserType() {
        Review fromClient = reviewFrom(client("ona", "Ona", "Onaitė"));
        assertEquals("Ona Onaitė", cellValue(form, "colReviewFrom", fromClient));
        assertEquals("Ona Onaitė", cellValue(form, "colReviewTo", fromClient));

        Review fromDriver = reviewFrom(driver("greitas"));
        assertEquals("Vairuotojas greitas", cellValue(form, "colReviewFrom", fromDriver));
        assertEquals("Vairuotojas greitas", cellValue(form, "colReviewTo", fromDriver));

        Review fromRestaurant = reviewFrom(restaurant(1, "Picerija"));
        assertEquals("Picerija", cellValue(form, "colReviewFrom", fromRestaurant));
        assertEquals("Picerija", cellValue(form, "colReviewTo", fromRestaurant));
    }

    @Test
    void reviewNamesFallBackToLogin() {
        BasicUser notARestaurantObject = client("fake", "A", "B");
        notARestaurantObject.setUserType("restaurant");
        Review review = reviewFrom(notARestaurantObject);
        assertEquals("fake", cellValue(form, "colReviewFrom", review));
        assertEquals("fake", cellValue(form, "colReviewTo", review));

        BasicUser admin = client("admin", "A", "B");
        admin.setUserType("admin");
        Review adminReview = reviewFrom(admin);
        assertEquals("admin", cellValue(form, "colReviewFrom", adminReview));
        assertEquals("admin", cellValue(form, "colReviewTo", adminReview));

        Review blankRestaurantName = reviewFrom(restaurant(5, " "));
        assertEquals("rest5", cellValue(form, "colReviewFrom", blankRestaurantName));
        assertEquals("rest5", cellValue(form, "colReviewTo", blankRestaurantName));
    }

    @Test
    void reviewWithoutUsersShowsPlaceholders() {
        Review review = new Review();

        assertEquals("-", cellValue(form, "colReviewFrom", review));
        assertEquals("—", cellValue(form, "colReviewTo", review));
    }

    @Test
    void reviewColumnsShowReviewData() {
        Review review = new Review();
        review.setId(11);
        review.setRating(5);
        review.setDateCreated(LocalDate.of(2026, 11, 1));
        review.setReviewText("Skanu");

        assertEquals(11, cellValue(form, "colReviewId", review));
        assertEquals(5, cellValue(form, "colReviewRating", review));
        assertEquals("2026-11-01", cellValue(form, "colReviewDate", review));
        assertEquals("Skanu", cellValue(form, "colReviewText", review));

        Review empty = new Review();
        assertEquals("", cellValue(form, "colReviewDate", empty));
        assertEquals("", cellValue(form, "colReviewText", empty));
    }

    // ---------- Įvertinimai ----------

    @Test
    void ratingColumnsShowRatingData() {
        Rating rating = new Rating();
        rating.setId(3);
        rating.setComment("Gerai");
        rating.setStars(4);
        rating.setDateCreated(LocalDate.of(2026, 1, 2));
        BasicUser author = client("a", "A", "A");
        author.setId(21);
        Driver driver = driver("d");
        driver.setId(22);
        rating.setAuthor(author);
        rating.setDriver(driver);
        rating.setRestaurant(restaurant(23, "R"));

        assertEquals(3, cellValue(form, "colRatingId", rating));
        assertEquals("Gerai", cellValue(form, "colRatingComment", rating));
        assertEquals(4, cellValue(form, "colRatingStars", rating));
        assertEquals(LocalDate.of(2026, 1, 2), cellValue(form, "colRatingDate", rating));
        assertEquals(21, cellValue(form, "colRatingAuthor", rating));
        assertEquals(22, cellValue(form, "colRatingDriver", rating));
        assertEquals(23, cellValue(form, "colRatingRestaurant", rating));

        Rating empty = new Rating();
        assertNull(cellValue(form, "colRatingAuthor", empty));
        assertNull(cellValue(form, "colRatingDriver", empty));
        assertNull(cellValue(form, "colRatingRestaurant", empty));
    }

    // ---------- Filtrai ----------

    @Test
    void typingInOrderFiltersReloadsOrders() {
        BasicUser admin = new BasicUser();
        admin.setAdmin(true);
        set(form, "loggedInUser", admin);
        ObservableList<FoodOrder> orders = get(form, "orders");

        for (String filter : List.of("txtFilterOrderName", "txtFilterOrderBuyer")) {
            FoodOrder placeholder = new FoodOrder();
            orders.setAll(placeholder);
            MainFormTestSupport.<TextField>get(form, filter).setText("x");
            assertTrue(isReplaced(orders, placeholder), filter + " klausytojas turi perkrauti sąrašą");
        }

        FoodOrder placeholder = new FoodOrder();
        orders.setAll(placeholder);
        MainFormTestSupport.<ComboBox<OrderStatus>>get(form, "cmbFilterOrderStatus")
                .setValue(OrderStatus.NEW);
        assertTrue(isReplaced(orders, placeholder), "būsenos filtras turi perkrauti sąrašą");
    }

    @Test
    void typingInUserFiltersReloadsUsers() {
        ObservableList<BasicUser> users = get(form, "users");

        for (String filter : List.of("txtFilterUserLogin", "txtFilterUserName",
                "txtFilterUserSurname", "txtFilterUserPhone")) {
            BasicUser placeholder = new BasicUser();
            users.setAll(placeholder);
            MainFormTestSupport.<TextField>get(form, filter).setText("x");
            assertTrue(isReplaced(users, placeholder), filter + " klausytojas turi perkrauti sąrašą");
        }
    }
}