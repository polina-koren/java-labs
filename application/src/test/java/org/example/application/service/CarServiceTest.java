package org.example.application.service;

import org.example.contracts.car.CarFilter;
import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.exception.EntityNotFoundException;
import org.example.infrastructure.persistence.InMemoryCarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarServiceTest {

    private InMemoryCarRepository carRepository;
    private CarService carService;

    private Car availableBmwBlack;
    private Car unavailableBmwWhite;
    private Car availableAudiRed;

    @BeforeEach
    void setUp() {
        carRepository = new InMemoryCarRepository();
        carService = new CarService(carRepository);

        Brand bmw = new Brand(UUID.randomUUID(), "BMW");
        Brand audi = new Brand(UUID.randomUUID(), "Audi");

        CarModel bmw320 = new CarModel(
                UUID.randomUUID(), bmw, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));

        CarModel audiA4 = new CarModel(
                UUID.randomUUID(), audi, "A4", "sedan", "diesel",
                190, 2.0, "automatic", "full", new BigDecimal("3500000"));

        availableBmwBlack = new Car(UUID.randomUUID(), bmw320, "Black", true, true);
        unavailableBmwWhite = new Car(UUID.randomUUID(), bmw320, "White", false, false);
        availableAudiRed = new Car(UUID.randomUUID(), audiA4, "Red", true, false);

        carRepository.save(availableBmwBlack);
        carRepository.save(unavailableBmwWhite);
        carRepository.save(availableAudiRed);
    }

    @Test
    void getCarByIdShouldReturnExistingCar() {
        Car result = carService.getCarById(availableBmwBlack.getId());

        assertEquals(availableBmwBlack.getId(), result.getId());
    }

    @Test
    void getCarByIdShouldThrowWhenCarDoesNotExist() {
        assertThrows(EntityNotFoundException.class, () -> carService.getCarById(UUID.randomUUID()));
    }

    @Test
    void getAvailableCarsShouldReturnOnlyAvailableCars() {
        List<Car> result = carService.getAvailableCars();

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(Car::isAvailable));
        assertFalse(result.stream().anyMatch(car -> car.getId().equals(unavailableBmwWhite.getId())));
    }

    @Test
    void filterCarsShouldApplyAllSpecifiedFilters() {
        CarFilter filter = new CarFilter();
        filter.setBrand("bmw");
        filter.setModel("320i");
        filter.setColor("black");
        filter.setBodyType("sedan");
        filter.setFuelType("petrol");
        filter.setTransmissionType("automatic");
        filter.setDriveType("rear");
        filter.setMinPower(180);
        filter.setMaxPower(190);
        filter.setMinEngineVolume(1.8);
        filter.setMaxEngineVolume(2.1);
        filter.setMinPrice(new BigDecimal("2500000"));
        filter.setMaxPrice(new BigDecimal("3100000"));

        List<Car> result = carService.filterCars(filter);

        assertEquals(1, result.size());
        assertEquals(availableBmwBlack.getId(), result.get(0).getId());
    }

    @Test
    void filterCarsShouldExcludeUnavailableCarsEvenIfOtherFieldsMatch() {
        CarFilter filter = new CarFilter();
        filter.setBrand("BMW");
        filter.setModel("320i");

        List<Car> result = carService.filterCars(filter);

        assertEquals(1, result.size());
        assertEquals(availableBmwBlack.getId(), result.get(0).getId());
    }
}
