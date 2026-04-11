package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.order.Order;
import org.example.domain.part.Part;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;
import org.example.infrastructure.persistence.mapper.*;
import org.example.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SystemAdministratorService {

    private final JpaUserRepository userRepository;

    private final JpaCarRepository carRepository;

    private final JpaPartRepository partRepository;

    private final JpaOrderRepository orderRepository;

    private final JpaTestDriveRequestRepository testDriveRepository;

    private final UserMapper userMapper;

    private final CarMapper carMapper;

    private final PartMapper partMapper;

    private final OrderMapper orderMapper;

    private final TestDriveRequestMapper testDriveRequestMapper;

    public User saveUser(User user) {

        return userMapper.toDomain(userRepository.save(userMapper.toEntity(user)));
    }

    public List<User> getAllUsers() {

        return userRepository.findAll().stream()
                .map(userMapper::toDomain)
                .toList();
    }

    public void deleteUser(UUID id) {

        userRepository.deleteById(id);
    }

    public Car saveCar(Car car) {

        return carMapper.toDomain(carRepository.save(carMapper.toEntity(car)));
    }

    public List<Car> getAllCars() {

        return carRepository.findAll().stream()
                .map(carMapper::toDomain)
                .toList();
    }

    public void deleteCar(UUID id) {

        carRepository.deleteById(id);
    }

    public Part savePart(Part part) {

        return partMapper.toDomain(partRepository.save(partMapper.toEntity(part)));
    }

    public List<Part> getAllParts() {

        return partRepository.findAll().stream()
                .map(partMapper::toDomain)
                .toList();
    }

    public void deletePart(UUID id) {

        partRepository.deleteById(id);
    }

    public Order saveOrder(Order order) {

        return orderMapper.toDomain(orderRepository.save(orderMapper.toEntity(order)));
    }

    public List<Order> getAllOrders() {

        return orderRepository.findAll().stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    public void deleteOrder(UUID id) {

        orderRepository.deleteById(id);
    }

    public TestDriveRequest saveTestDriveRequest(TestDriveRequest request) {

        return testDriveRequestMapper.toDomain(testDriveRepository.save(testDriveRequestMapper.toEntity(request)));
    }

    public List<TestDriveRequest> getAllTestDriveRequests() {

        return testDriveRepository.findAll().stream()
                .map(testDriveRequestMapper::toDomain)
                .toList();
    }

    public void deleteTestDriveRequest(UUID id) {

        testDriveRepository.deleteById(id);
    }
}