package com.example.kursinisweb.controllers;

import com.example.kursinisweb.model.Driver;
import com.example.kursinisweb.repo.DriverRepo;
import com.example.kursinisweb.repo.FoodOrderRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Užfiksuoja DriverController.insertDriver() ir updateDriverById() elgseną prieš pertvarkymą. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DriverControllerTest {

    @Mock DriverRepo driverRepo;
    @Mock FoodOrderRepo foodOrderRepo;
    @InjectMocks DriverController controller;

    private Driver driver;

    @BeforeEach
    void setUp() {
        driver = new Driver();
        driver.setId(3);
        driver.setName("Jonas");
        driver.setSurname("Jonaitis");
        driver.setPhoneNumber("111");
        driver.setLicence("B");
        when(driverRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(driverRepo.findById(3)).thenReturn(Optional.of(driver));
    }

    @Test
    void insertDriverSavesAndReturnsDriver() {
        Driver result = controller.insertDriver(driver);

        assertSame(driver, result);
        verify(driverRepo).save(driver);
    }

    @Test
    void updateDriverByIdChangesOnlyGivenFields() {
        Driver result = controller.updateDriverById("{\"name\":\"Petras\",\"licence\":\"C\"}", 3);

        assertEquals("Petras", result.getName());
        assertEquals("C", result.getLicence());
        assertEquals("Jonaitis", result.getSurname());
        assertEquals("111", result.getPhoneNumber());
    }

    @Test
    void updateDriverByIdChangesAllFields() {
        Driver result = controller.updateDriverById(
                "{\"name\":\"A\",\"surname\":\"B\",\"phoneNumber\":\"222\",\"licence\":\"C\"}", 3);

        assertEquals("A", result.getName());
        assertEquals("B", result.getSurname());
        assertEquals("222", result.getPhoneNumber());
        assertEquals("C", result.getLicence());
    }

    @Test
    void updateDriverByIdWithEmptyJsonKeepsEverything() {
        Driver result = controller.updateDriverById("{}", 3);

        assertEquals("Jonas", result.getName());
        assertEquals("B", result.getLicence());
        verify(driverRepo).save(driver);
    }

    @Test
    void updateDriverByIdUnknownThrows() {
        when(driverRepo.findById(99)).thenReturn(Optional.empty());

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> controller.updateDriverById("{}", 99));
        assertEquals("Driver not found", e.getMessage());
    }
}