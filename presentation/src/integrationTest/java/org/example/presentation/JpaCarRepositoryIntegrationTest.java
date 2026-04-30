package org.example.presentation;

import org.example.infrastructure.persistence.entity.BrandEntity;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.example.infrastructure.persistence.repository.JpaBrandRepository;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = PresentationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
public class JpaCarRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JpaCarRepository carRepository;

    @Autowired
    private JpaBrandRepository brandRepository;

    @Autowired
    private JpaCarModelRepository carModelRepository;

    @Test
    void shouldSaveAndFindCar() {
        carRepository.deleteAll();
        carModelRepository.deleteAll();
        brandRepository.deleteAll();

        BrandEntity brand = new BrandEntity();
        brand.setId(UUID.randomUUID());
        brand.setName("Test Brand");
        brand = brandRepository.save(brand);

        CarModelEntity model = new CarModelEntity();
        model.setId(UUID.randomUUID());
        model.setName("Test Model");
        model.setBrand(brand);
        model.setBodyType("sedan");
        model.setFuelType("gasoline");
        model.setEnginePower(150);
        model.setEngineVolume(2.0);
        model.setTransmissionType("automatic");
        model.setDriveType("fwd");
        model.setBasePrice(new BigDecimal("3000000"));
        model = carModelRepository.save(model);

        CarEntity car = new CarEntity();
        car.setId(UUID.randomUUID());
        car.setModel(model);
        car.setColor("Black");
        car.setAvailable(true);
        car.setAvailableForTestDrive(true);
        car.setRemoved(false);

        CarEntity savedCar = carRepository.saveAndFlush(car);

        var found = carRepository.findById(savedCar.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getColor()).isEqualTo("Black");
        assertThat(found.get().isAvailable()).isTrue();
    }
}
