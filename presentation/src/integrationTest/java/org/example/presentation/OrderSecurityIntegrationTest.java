package org.example.presentation;

import org.example.domain.order.StockOrderStatus;
import org.example.infrastructure.persistence.entity.BrandEntity;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.example.infrastructure.persistence.entity.StockOrderEntity;
import org.example.infrastructure.persistence.repository.JpaBrandRepository;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.example.infrastructure.persistence.repository.JpaOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = PresentationApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
public class OrderSecurityIntegrationTest extends AbstractIntegrationTest {

    private static final String USER_1 = "keycloak-user-1";
    private static final String USER_2 = "keycloak-user-2";
    private static final String MANAGER = "keycloak-manager-1";
    private static final String ADMIN = "keycloak-admin-1";
    private static final String WAREHOUSE_ADMIN = "keycloak-warehouse-admin-1";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaOrderRepository orderRepository;

    @Autowired
    private JpaCarRepository carRepository;

    @Autowired
    private JpaCarModelRepository carModelRepository;

    @Autowired
    private JpaBrandRepository brandRepository;

    private UUID user1OrderId;
    private UUID user2OrderId;
    private UUID paidOrderId;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        carRepository.deleteAll();
        carModelRepository.deleteAll();
        brandRepository.deleteAll();

        user1OrderId = createStockOrder(USER_1, StockOrderStatus.CREATED);
        user2OrderId = createStockOrder(USER_2, StockOrderStatus.CREATED);
        paidOrderId = createStockOrder(USER_1, StockOrderStatus.PAID);
    }

    @Test
    void shouldReturnUnauthorizedWhenRequestHasNoJwt() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userShouldSeeOnlyOwnOrders() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwtWithRoles(USER_1, "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].ownerId", everyItem(org.hamcrest.Matchers.equalTo(USER_1))));
    }

    @Test
    void userShouldNotReadAnotherUserOrder() throws Exception {
        mockMvc.perform(get("/api/orders/{id}", user2OrderId).with(jwtWithRoles(USER_1, "USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void userShouldNotCancelAnotherUserOrder() throws Exception {
        mockMvc.perform(post("/api/orders/{id}/cancel", user2OrderId).with(jwtWithRoles(USER_1, "USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerShouldCancelOwnOrder() throws Exception {
        mockMvc.perform(post("/api/orders/{id}/cancel", user1OrderId).with(jwtWithRoles(USER_1, "USER")))
                .andExpect(status().isNoContent());
    }

    @Test
    void managerShouldSeeAllOrders() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwtWithRoles(MANAGER, "MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void adminShouldSeeAllOrders() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwtWithRoles(ADMIN, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void warehouseAdminShouldNotGetAllOrders() throws Exception {
        mockMvc.perform(get("/api/orders").with(jwtWithRoles(WAREHOUSE_ADMIN, "WAREHOUSE_ADMIN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void warehouseAdminShouldMarkPaidStockOrderReadyForDelivery() throws Exception {
        mockMvc.perform(post("/api/orders/{id}/stock/ready-for-delivery", paidOrderId)
                        .with(jwtWithRoles(WAREHOUSE_ADMIN, "WAREHOUSE_ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminShouldAssignManager() throws Exception {
        mockMvc.perform(post("/api/orders/{orderId}/assign-manager/{managerId}", user1OrderId, MANAGER)
                        .with(jwtWithRoles(ADMIN, "ADMIN")))
                .andExpect(status().isNoContent());
    }

    private UUID createStockOrder(String ownerId, StockOrderStatus status) {
        CarEntity car = createCar();

        StockOrderEntity order = new StockOrderEntity();
        order.setOwnerId(ownerId);
        order.setManagerId(status == StockOrderStatus.CREATED ? null : MANAGER);
        order.setCar(car);
        order.setStatus(status);
        order.setRemoved(false);

        return orderRepository.save(order).getId();
    }

    private CarEntity createCar() {
        BrandEntity brand = new BrandEntity();
        brand.setName("BMW-" + UUID.randomUUID());
        brand.setRemoved(false);
        brand = brandRepository.save(brand);

        CarModelEntity model = new CarModelEntity();
        model.setBrand(brand);
        model.setName("M5-" + UUID.randomUUID());
        model.setBodyType("Sedan");
        model.setFuelType("Gasoline");
        model.setEnginePower(600);
        model.setEngineVolume(4.4);
        model.setTransmissionType("Automatic");
        model.setDriveType("AWD");
        model.setBasePrice(BigDecimal.valueOf(10_000_000));
        model.setRemoved(false);
        model = carModelRepository.save(model);

        CarEntity car = new CarEntity();
        car.setModel(model);
        car.setColor("Black");
        car.setAvailable(true);
        car.setAvailableForTestDrive(true);
        car.setRemoved(false);

        return carRepository.save(car);
    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtWithRoles(String subject, String... roles) {
        GrantedAuthority[] authorities = Arrays.stream(roles)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toArray(GrantedAuthority[]::new);

        return jwt()
                .jwt(jwt -> jwt
                        .subject(subject)
                        .claim("sub", subject)
                        .claim("preferred_username", subject)
                        .claim("realm_access", Map.of("roles", List.of(roles)))
                )
                .authorities(authorities);
    }
}
