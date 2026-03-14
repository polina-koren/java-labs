package org.example.domain.model;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.IncompatibleComponentException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CarConfigurationTest {

    @Test
    void shouldCalculateTotalPriceWhenConfigurationIsValid() {
        Brand brand = new Brand(UUID.randomUUID(), "Toyota");

        CarModel model = new CarModel(
                UUID.randomUUID(),
                brand,
                "Camry",
                "Sedan",
                "Petrol",
                249,
                2.5,
                "Automatic",
                "FWD",
                BigDecimal.valueOf(3_000_000)
        );

        ComponentOption wheels = new ComponentOption(
                ComponentType.WHEELS,
                "19-inch wheels",
                new Money(BigDecimal.valueOf(100_000)),
                Set.of(model.getId())
        );

        ComponentOption interior = new ComponentOption(
                ComponentType.INTERIOR,
                "Leather interior",
                new Money(BigDecimal.valueOf(150_000)),
                Set.of(model.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                model,
                Set.of(ComponentType.WHEELS, ComponentType.INTERIOR),
                Set.of(wheels, interior)
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);
        configuration.selectOption(wheels);
        configuration.selectOption(interior);

        assertEquals(
                new Money(BigDecimal.valueOf(3_250_000)),
                configuration.calculateTotalPrice()
        );
    }

    @Test
    void shouldThrowWhenOptionIsIncompatible() {
        Brand toyota = new Brand(UUID.randomUUID(), "Toyota");
        Brand bmw = new Brand(UUID.randomUUID(), "BMW");

        CarModel camry = new CarModel(
                UUID.randomUUID(),
                toyota,
                "Camry",
                "Sedan",
                "Petrol",
                249,
                2.5,
                "Automatic",
                "FWD",
                BigDecimal.valueOf(3_000_000)
        );

        CarModel x5 = new CarModel(
                UUID.randomUUID(),
                bmw,
                "X5",
                "SUV",
                "Diesel",
                300,
                3.0,
                "Automatic",
                "AWD",
                BigDecimal.valueOf(6_000_000)
        );

        ComponentOption incompatibleWheels = new ComponentOption(
                ComponentType.WHEELS,
                "BMW wheels",
                new Money(BigDecimal.valueOf(100_000)),
                Set.of(x5.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                camry,
                Set.of(ComponentType.WHEELS),
                Set.of(incompatibleWheels)
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);

        assertThrows(
                IncompatibleComponentException.class,
                () -> configuration.selectOption(incompatibleWheels)
        );
    }

    @Test
    void shouldThrowWhenRequiredComponentIsMissing() {
        Brand brand = new Brand(UUID.randomUUID(), "Toyota");

        CarModel model = new CarModel(
                UUID.randomUUID(),
                brand,
                "Camry",
                "Sedan",
                "Petrol",
                249,
                2.5,
                "Automatic",
                "FWD",
                BigDecimal.valueOf(3_000_000)
        );

        ComponentOption wheels = new ComponentOption(
                ComponentType.WHEELS,
                "19-inch wheels",
                new Money(BigDecimal.valueOf(100_000)),
                Set.of(model.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                model,
                Set.of(ComponentType.WHEELS, ComponentType.INTERIOR),
                Set.of(wheels)
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);
        configuration.selectOption(wheels);

        assertThrows(
                DomainValidationException.class,
                configuration::calculateTotalPrice
        );
    }
}