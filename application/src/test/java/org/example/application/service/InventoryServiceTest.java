package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.part.Part;
import org.example.infrastructure.persistence.InMemoryCarRepository;
import org.example.infrastructure.persistence.InMemoryPartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryServiceTest {

    private InMemoryCarRepository carRepository;
    private InMemoryPartRepository partRepository;
    private InventoryService inventoryService;

    private Car car;
    private Part part;

    @BeforeEach
    void setUp() {
        carRepository = new InMemoryCarRepository();
        partRepository = new InMemoryPartRepository();
        inventoryService = new InventoryService(carRepository, partRepository);

        Brand brand = new Brand(UUID.randomUUID(), "BMW");
        CarModel model = new CarModel(
                UUID.randomUUID(), brand, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));
        car = new Car(UUID.randomUUID(), model, "Black", true, true);
        part = new Part(UUID.randomUUID(), "Brake pads", new BigDecimal("25000"));
    }

    @Test
    void addCarShouldSaveCar() {
        inventoryService.addCar(car);

        assertEquals(1, inventoryService.getAllCars().size());
        assertEquals(car.getId(), inventoryService.getAllCars().get(0).getId());
    }

    @Test
    void addPartShouldSavePart() {
        inventoryService.addPart(part);

        assertEquals(1, inventoryService.getAllParts().size());
        assertEquals(part.getId(), inventoryService.getAllParts().get(0).getId());
    }

    @Test
    void getCarByIdShouldReturnSavedCar() {
        inventoryService.addCar(car);

        Car result = inventoryService.getCarById(car.getId());

        assertEquals(car.getId(), result.getId());
    }

    @Test
    void updateCarShouldPersistChanges() {
        inventoryService.addCar(car);
        car.setAvailable(false);

        inventoryService.updateCar(car);

        assertFalse(inventoryService.getCarById(car.getId()).isAvailable());
    }

    @Test
    void updatePartShouldPersistChanges() {
        inventoryService.addPart(part);
        part.updatePrice(new BigDecimal("30000"));

        inventoryService.updatePart(part);

        assertEquals(new BigDecimal("30000"), inventoryService.getPartById(part.getId()).getPrice());
    }

    @Test
    void updateCarShouldThrowForUnknownCar() {
        assertThrows(IllegalArgumentException.class, () -> inventoryService.updateCar(car));
    }

    @Test
    void updatePartShouldThrowForUnknownPart() {
        assertThrows(IllegalArgumentException.class, () -> inventoryService.updatePart(part));
    }
}
