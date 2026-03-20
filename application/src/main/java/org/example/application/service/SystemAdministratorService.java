package org.example.application.service;

import org.example.application.repository.*;
import org.example.application.repository.TestDriveRequestRepository;
import org.example.domain.car.Car;
import org.example.domain.order.Order;
import org.example.domain.part.Part;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;

import java.util.List;
import java.util.UUID;

public class SystemAdministratorService {

    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final PartRepository partRepository;
    private final OrderRepository orderRepository;
    private final TestDriveRequestRepository testDriveRepository;

    public SystemAdministratorService(
            UserRepository userRepository,
            CarRepository carRepository,
            PartRepository partRepository,
            OrderRepository orderRepository,
            TestDriveRequestRepository testDriveRepository
    ) {
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.partRepository = partRepository;
        this.orderRepository = orderRepository;
        this.testDriveRepository = testDriveRepository;
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(UUID id) {
        userRepository.deleteById(id);
    }

    public Car saveCar(Car car) {
        return carRepository.save(car);
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public void deleteCar(UUID id) {
        carRepository.deleteById(id);
    }

    public Part savePart(Part part) {
        return partRepository.save(part);
    }

    public List<Part> getAllParts() {
        return partRepository.findAll();
    }

    public void deletePart(UUID id) {
        partRepository.deleteById(id);
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public void deleteOrder(UUID id) {
        orderRepository.deleteById(id);
    }

    public TestDriveRequest saveTestDriveRequest(TestDriveRequest request) {
        return testDriveRepository.save(request);
    }

    public List<TestDriveRequest> getAllTestDriveRequests() {
        return testDriveRepository.findAll();
    }

    public void deleteTestDriveRequest(UUID id) {
        testDriveRepository.deleteById(id);
    }
}