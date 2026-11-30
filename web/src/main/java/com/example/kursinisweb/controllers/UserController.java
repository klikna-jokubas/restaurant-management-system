package com.example.kursinisweb.controllers;

import com.example.kursinisweb.model.*;
import com.example.kursinisweb.repo.BasicUserRepo;
import com.example.kursinisweb.repo.RestaurantRepo;
import com.example.kursinisweb.repo.UserRepo;
import com.example.kursinisweb.util.PasswordUtil;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;

@RestController

public class UserController {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private RestaurantRepo restaurantRepo;
    @Autowired
    private BasicUserRepo basicUserRepo;


    @GetMapping("getAllUsers")
    public @ResponseBody Iterable<User> getAllUsers(){
        return userRepo.findAll();
    }
    @GetMapping("getAllRestaurants")
    public @ResponseBody Iterable<Restaurant> getAllRestaurants(){
        return restaurantRepo.findAll();
    }

    @PostMapping(value = "validateUser")
    public @ResponseBody User validateUser(@RequestBody String info) {

        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);

        var login = properties.getProperty("login");
        var password = properties.getProperty("password");

        User user = userRepo.getUserByLogin(login);

        if (user == null) {
            return null;
        }

        if (!PasswordUtil.checkPassword(password, user.getPassword())) {
            return null;
        }

        return user;
    }


    @PutMapping("updateUser")
    public User updateUser(@RequestBody Map<String, Object> data) {
        User existing = userRepo.findById(parseId(data.get("id")))
                .orElseThrow(() -> new RuntimeException("User not found"));

        updateCommonFields(existing, data);
        updatePassword(existing, data);
        updateTypeSpecificFields(existing, data);

        return userRepo.save(existing);
    }

    private static int parseId(Object id) {
        return id instanceof Number number ? number.intValue() : Integer.parseInt(id.toString());
    }

    private static void updateCommonFields(User user, Map<String, Object> data) {
        setIfPresent(data, "name", user::setName);
        setIfPresent(data, "surname", user::setSurname);
        setIfPresent(data, "phoneNumber", user::setPhoneNumber);
    }

    private static void updatePassword(User user, Map<String, Object> data) {
        String raw = (String) data.get("password");
        if (raw != null && !raw.isBlank()) {
            user.setPassword(PasswordUtil.hashPassword(raw));
        }
    }

    private static void updateTypeSpecificFields(User user, Map<String, Object> data) {
        if (user instanceof BasicUser basic) {
            setIfPresent(data, "address", basic::setAddress);
        }
        if (user instanceof Driver driver) {
            setIfPresent(data, "vehicleType", value -> driver.setVehicleType(VehicleType.valueOf(value)));
        }
    }

    private static void setIfPresent(Map<String, Object> data, String key, Consumer<String> setter) {
        if (data.containsKey(key)) {
            setter.accept((String) data.get(key));
        }
    }



    @PutMapping(value = "updateUserById/{id}")
    public @ResponseBody User updateUserById(@RequestBody String info, @PathVariable int id){
        User user = userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found"));
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        var name = properties.getProperty("name");
        user.setName(name);
        userRepo.save(user);
        return userRepo.getReferenceById(user.getId());
    }


    @DeleteMapping(value = "deleteUser/{id}")
    public @ResponseBody String deleteUser(@PathVariable int id){
        userRepo.deleteById(id);
        User user = userRepo.findById(id).orElse(null);
        if(user != null) {
            return "fail on delete";
        }
        else {
            return "success";
        }
    }

    @PostMapping("registerUser")
    public @ResponseBody User registerUser(@RequestBody String info) {

        Gson gson = new Gson();
        Properties props = gson.fromJson(info, Properties.class);

        String userType = props.getProperty("userType");
        String login = props.getProperty("login");
        String password = props.getProperty("password");  // RAW (plain)
        String name = props.getProperty("name");
        String surname = props.getProperty("surname");
        String phone = props.getProperty("phoneNumber");
        String address = props.getProperty("address");

        if (userType == null) {
            throw new RuntimeException("Missing userType");
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        if (userType.equals("client")) {
            BasicUser client = new BasicUser();
            client.setUserType("client");
            client.setLogin(login);
            client.setPassword(hashedPassword); // ⬅ HASHED
            client.setName(name);
            client.setSurname(surname);
            client.setPhoneNumber(phone);
            client.setAddress(address);

            userRepo.save(client);
            return client;
        }

        if (userType.equals("driver")) {
            Driver driver = new Driver();
            driver.setUserType("driver");
            driver.setLogin(login);
            driver.setPassword(hashedPassword); // ⬅ HASHED
            driver.setName(name);
            driver.setSurname(surname);
            driver.setPhoneNumber(phone);
            driver.setAddress(address);

            driver.setLicence(props.getProperty("licence"));
            driver.setBDate(LocalDate.parse(props.getProperty("bDate")));
            driver.setVehicleType(VehicleType.valueOf(props.getProperty("vehicleType")));

            userRepo.save(driver);
            return driver;
        }

        throw new RuntimeException("Invalid userType: " + userType);
    }



}
