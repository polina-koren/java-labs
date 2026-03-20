package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.*;
import org.example.infrastructure.persistence.InMemoryCarModelRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CarConfigurationServiceTest {

    @Test
    void shouldCreateConfigurationAndCalculatePrice() {
        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel bmw320CarModel = new CarModel(
                UUID.randomUUID(),
                brand,
                "320i",
                "Sedan",
                "Petrol",
                184,
                2.0,
                "Automatic",
                "RWD",
                BigDecimal.valueOf(2_000_000)
        );

        ComponentOption wheels18 = new ComponentOption(
                ComponentType.WHEELS,
                "18 inch wheels",
                Money.of(100000),
                Set.of(bmw320CarModel.getId())
        );

        ComponentOption automatic = new ComponentOption(
                ComponentType.TRANSMISSION,
                "Automatic transmission",
                Money.of(150000),
                Set.of(bmw320CarModel.getId())
        );

        ComponentOption leather = new ComponentOption(
                ComponentType.INTERIOR,
                "Leather interior",
                Money.of(200000),
                Set.of(bmw320CarModel.getId())
        );

        ComponentOption steering = new ComponentOption(
                ComponentType.STEERING,
                "M-Sport heated steering",
                Money.of(25000),
                Set.of(bmw320CarModel.getId())
        );

        CarConfigurationModel bmw320 = new CarConfigurationModel(
                bmw320CarModel,
                Set.of(
                        ComponentType.WHEELS,
                        ComponentType.TRANSMISSION,
                        ComponentType.INTERIOR,
                        ComponentType.STEERING
                ),
                Set.of(wheels18, automatic, leather, steering)
        );

        InMemoryCarModelRepository repository = new InMemoryCarModelRepository(List.of(bmw320));
        CarConfigurationService service = new CarConfigurationService(repository);

        CarConfigurationModel model = service.getModel("320i");
        CarConfiguration configuration = service.createConfiguration(model);

        service.selectOptions(configuration, wheels18);
        service.selectOptions(configuration, automatic);
        service.selectOptions(configuration, leather);
        service.selectOptions(configuration, steering);

        Money totalPrice = service.calculateTotalPrice(configuration);

        assertEquals(Money.of(2475000), totalPrice);
    }

    @Test
    void getModelShouldThrowWhenModelDoesNotExist() {
        InMemoryCarModelRepository repository = new InMemoryCarModelRepository(List.of());
        CarConfigurationService service = new CarConfigurationService(repository);

        assertThrows(EntityNotFoundException.class, () -> service.getModel("BMW 999"));
    }

    @Test
    void getAllModelsShouldReturnEmptyListWhenRepositoryIsEmpty() {
        InMemoryCarModelRepository repository = new InMemoryCarModelRepository(List.of());
        CarConfigurationService service = new CarConfigurationService(repository);

        assertTrue(service.getAllModels().isEmpty());
    }

    @Test
    void createConfigurationShouldThrowWhenModelIsNull() {
        InMemoryCarModelRepository repository = new InMemoryCarModelRepository(List.of());
        CarConfigurationService service = new CarConfigurationService(repository);

        assertThrows(DomainValidationException.class, () -> service.createConfiguration(null));
    }
}
