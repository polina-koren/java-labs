package org.example;

import org.example.application.service.CarConfigurationService;
import org.example.contracts.dto.CarModelDto;
import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.model.*;
import org.example.infrastructure.persistence.InMemoryCarModelRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class App {
    public static void main(String[] args) {
        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel baseCarModel = new CarModel(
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
                Set.of(baseCarModel.getId())
        );

        ComponentOption transmission = new ComponentOption(
                ComponentType.TRANSMISSION,
                "Sport automatic transmission",
                Money.of(150_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption steering = new ComponentOption(
                ComponentType.STEERING,
                "Heated steering wheel",
                Money.of(25_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption interior = new ComponentOption(
                ComponentType.INTERIOR,
                "Leather interior",
                Money.of(200_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption engine = new ComponentOption(
                ComponentType.ENGINE,
                "3.0 Turbo engine",
                Money.of(500_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption body = new ComponentOption(
                ComponentType.BODY,
                "Sport body kit",
                Money.of(180_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption color = new ComponentOption(
                ComponentType.COLOR,
                "Metallic black",
                Money.of(80_000),
                Set.of(baseCarModel.getId())
        );

        ComponentOption electronics = new ComponentOption(
                ComponentType.ELECTRONICS,
                "Parking assistant",
                Money.of(120_000),
                Set.of(baseCarModel.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                baseCarModel,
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

        InMemoryCarModelRepository repository = new InMemoryCarModelRepository(List.of(configurationModel));
        CarConfigurationService service = new CarConfigurationService(repository);

        List<CarModelDto> models = service.getAllModels();

        System.out.println("Available models:");
        for (CarModelDto model : models) {
            System.out.println(model.getName() + " base price: " + model.getBasePrice());
        }

        CarConfiguration configuration = service.createConfiguration(service.getModel("X5"));
        service.selectOptions(configuration, wheels);
        service.selectOptions(configuration, transmission);
        service.selectOptions(configuration, steering);
        service.selectOptions(configuration, interior);
        service.selectOptions(configuration, engine);
        service.selectOptions(configuration, body);
        service.selectOptions(configuration, color);
        service.selectOptions(configuration, electronics);

        System.out.println("Configured total price: " + service.calculateTotalPrice(configuration));
    }
}
