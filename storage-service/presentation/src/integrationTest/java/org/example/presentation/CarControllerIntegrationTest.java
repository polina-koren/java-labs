package org.example.presentation;

import org.example.infrastructure.entity.BrandEntity;
import org.example.infrastructure.entity.CarEntity;
import org.example.infrastructure.entity.CarModelEntity;
import org.example.infrastructure.repository.JpaBrandRepository;
import org.example.infrastructure.repository.JpaCarModelRepository;
import org.example.infrastructure.repository.JpaCarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UUID savedCarId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM car_configuration_model_options");
        jdbcTemplate.execute("DELETE FROM car_configuration_model_required_types");
        jdbcTemplate.execute("DELETE FROM component_option_compatible_models");
        jdbcTemplate.execute("DELETE FROM part_compatible_models");
        jdbcTemplate.execute("DELETE FROM car_configuration_models");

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
        model.setBodyType("sedan");
        model.setFuelType("gasoline");
        model.setEnginePower(600);
        model.setEngineVolume(4.4);
        model.setTransmissionType("automatic");
        model.setDriveType("awd");
        model.setBasePrice(new BigDecimal("5000000"));
        model = carModelRepository.save(model);

        CarEntity car = new CarEntity();
        car.setId(UUID.randomUUID());
        car.setModel(model);
        car.setColor("Blue");
        car.setAvailable(true);
        car.setAvailableForTestDrive(true);
        car.setRemoved(false);

        savedCarId = carRepository.save(car).getId();
    }

    @Test
    void shouldReturnCarById() throws Exception {
        mockMvc.perform(get("/api/cars/{id}", savedCarId)
                        .with(jwt()
                                .jwt(jwt -> jwt
                                        .subject("00000000-0000-0000-0000-000000000001")
                                        .claim("preferred_username", "test-user")
                                        .claim("realm_access", Map.of(
                                                "roles", List.of("USER")
                                        ))
                                )
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                        ))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnCarsList() throws Exception {
        mockMvc.perform(get("/api/cars")
                        .with(jwt()
                                .jwt(jwt -> jwt
                                        .subject("00000000-0000-0000-0000-000000000001")
                                        .claim("preferred_username", "test-user")
                                        .claim("realm_access", Map.of(
                                                "roles", List.of("USER")
                                        ))
                                )
                                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                        ))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"));
    }
}
