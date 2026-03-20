package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.order.StockOrder;
import org.example.domain.part.Part;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SystemAdministratorServiceTest {

    private InMemoryUserRepository userRepository;
    private InMemoryCarRepository carRepository;
    private InMemoryPartRepository partRepository;
    private InMemoryOrderRepository orderRepository;
    private InMemoryTestDriveRequestRepository requestRepository;

    private SystemAdministratorService service;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        carRepository = new InMemoryCarRepository();
        partRepository = new InMemoryPartRepository();
        orderRepository = new InMemoryOrderRepository();
        requestRepository = new InMemoryTestDriveRequestRepository();

        service = new SystemAdministratorService(
                userRepository,
                carRepository,
                partRepository,
                orderRepository,
                requestRepository
        );
    }

    @Test
    void shouldSaveAndDeleteEntities() {
        User admin = new User(UUID.randomUUID(), "Admin", UserRole.SYSTEM_ADMINISTRATOR);
        User client = new User(UUID.randomUUID(), "Client", UserRole.CLIENT);

        Brand brand = new Brand(UUID.randomUUID(), "Toyota");

        CarModel carModel = new CarModel(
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

        Car car = new Car(
                UUID.randomUUID(),
                carModel,
                "Black",
                true,
                true
        );

        Part part = new Part(
                UUID.randomUUID(),
                "Brake pads",
                BigDecimal.valueOf(12_000)
        );

        StockOrder order = new StockOrder(
                UUID.randomUUID(),
                client,
                car
        );

        TestDriveRequest request = new TestDriveRequest(
                UUID.randomUUID(),
                client,
                car,
                LocalDateTime.now().plusDays(1)
        );

        service.saveUser(admin);
        service.saveUser(client);
        service.saveCar(car);
        service.savePart(part);
        service.saveOrder(order);
        service.saveTestDriveRequest(request);

        assertEquals(2, service.getAllUsers().size());
        assertEquals(1, service.getAllCars().size());
        assertEquals(1, service.getAllParts().size());
        assertEquals(1, service.getAllOrders().size());
        assertEquals(1, service.getAllTestDriveRequests().size());

        service.deleteUser(client.getId());
        service.deleteCar(car.getId());
        service.deletePart(part.getId());
        service.deleteOrder(order.getId());
        service.deleteTestDriveRequest(request.getId());

        assertEquals(1, service.getAllUsers().size());
        assertEquals(0, service.getAllCars().size());
        assertEquals(0, service.getAllParts().size());
        assertEquals(0, service.getAllOrders().size());
        assertEquals(0, service.getAllTestDriveRequests().size());
    }
}