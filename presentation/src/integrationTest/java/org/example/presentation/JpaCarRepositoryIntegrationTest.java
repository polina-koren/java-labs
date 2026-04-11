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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = PresentationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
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
        BrandEntity brand = new BrandEntity();
        brand.setId(UUID.randomUUID());
        brand.setName("Test Brand");
        brand = brandRepository.save(brand);

        CarModelEntity model = new CarModelEntity();
        model.setId(UUID.randomUUID());
        model.setName("Test Model");
        model.setBrand(brand);
        model = carModelRepository.save(model);

        CarEntity car = new CarEntity();
        car.setId(UUID.randomUUID());
        car.setModel(model);
        car.setColor("Black");
        car.setAvailable(true);
        car.setRemoved(false);

        carRepository.save(car);

        var found = carRepository.findById(car.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getColor()).isEqualTo("Black");
        assertThat(found.get().isAvailable()).isTrue();
    }
}
