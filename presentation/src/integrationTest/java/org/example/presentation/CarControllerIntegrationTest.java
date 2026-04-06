package org.example.presentation;

import org.example.infrastructure.persistence.entity.BrandEntity;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.example.infrastructure.persistence.repository.JpaBrandRepository;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        classes = PresentationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
public class CarControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaCarRepository carRepository;

    @Autowired
    private JpaCarModelRepository carModelRepository;

    @Autowired
    private JpaBrandRepository brandRepository;

    private UUID savedCarId;

    @BeforeEach
    void setUp() {
        carRepository.deleteAll();
        carModelRepository.deleteAll();
        brandRepository.deleteAll();

        BrandEntity brand = new BrandEntity();
        brand.setId(UUID.randomUUID());
        brand.setName("BMW");
        brand = brandRepository.save(brand);

        CarModelEntity model = new CarModelEntity();
        model.setId(UUID.randomUUID());
        model.setName("M5");
        model.setBrand(brand);
        model = carModelRepository.save(model);

        CarEntity car = new CarEntity();
        car.setId(UUID.randomUUID());
        car.setModel(model);
        car.setColor("Blue");
        car.setAvailable(true);
        car.setRemoved(false);

        savedCarId = carRepository.save(car).getId();
    }

    @Test
    void shouldReturnCarById() throws Exception {
        mockMvc.perform(get("/api/cars/{id}", savedCarId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnCarsList() throws Exception {
        mockMvc.perform(get("/api/cars"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }
}
