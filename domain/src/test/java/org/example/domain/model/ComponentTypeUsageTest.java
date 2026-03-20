package org.example.domain.model;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComponentTypeUsageTest {

    @Test
    void shouldUseAllComponentTypesInConfiguration() {
        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel carModel = new CarModel(
                UUID.randomUUID(),
                brand,
                "X5",
                "SUV",
                "Petrol",
                300,
                3.0,
                "Automatic",
                "AWD",
                BigDecimal.valueOf(6_000_000)
        );

        ComponentOption wheels = new ComponentOption(
                ComponentType.WHEELS,
                "20 inch wheels",
                Money.of(100_000),
                Set.of(carModel.getId())
        );

        ComponentOption transmission = new ComponentOption(
                ComponentType.TRANSMISSION,
                "Automatic transmission",
                Money.of(150_000),
                Set.of(carModel.getId())
        );

        ComponentOption steering = new ComponentOption(
                ComponentType.STEERING,
                "Heated steering wheel",
                Money.of(25_000),
                Set.of(carModel.getId())
        );

        ComponentOption interior = new ComponentOption(
                ComponentType.INTERIOR,
                "Leather interior",
                Money.of(200_000),
                Set.of(carModel.getId())
        );

        ComponentOption engine = new ComponentOption(
                ComponentType.ENGINE,
                "3.0 Turbo engine",
                Money.of(500_000),
                Set.of(carModel.getId())
        );

        ComponentOption body = new ComponentOption(
                ComponentType.BODY,
                "Sport body kit",
                Money.of(180_000),
                Set.of(carModel.getId())
        );

        ComponentOption color = new ComponentOption(
                ComponentType.COLOR,
                "Metallic black",
                Money.of(80_000),
                Set.of(carModel.getId())
        );

        ComponentOption electronics = new ComponentOption(
                ComponentType.ELECTRONICS,
                "Parking assistant",
                Money.of(120_000),
                Set.of(carModel.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                carModel,
                Set.of(
                        ComponentType.WHEELS,
                        ComponentType.TRANSMISSION,
                        ComponentType.STEERING,
                        ComponentType.INTERIOR,
                        ComponentType.ENGINE,
                        ComponentType.BODY,
                        ComponentType.COLOR,
                        ComponentType.ELECTRONICS
                ),
                Set.of(
                        wheels,
                        transmission,
                        steering,
                        interior,
                        engine,
                        body,
                        color,
                        electronics
                )
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);
        configuration.selectOption(wheels);
        configuration.selectOption(transmission);
        configuration.selectOption(steering);
        configuration.selectOption(interior);
        configuration.selectOption(engine);
        configuration.selectOption(body);
        configuration.selectOption(color);
        configuration.selectOption(electronics);

        assertEquals(
                Money.of(7_355_000),
                configuration.calculateTotalPrice()
        );
    }
}