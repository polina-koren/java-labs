package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.order.Order;
import org.example.domain.part.Part;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.mapper.*;
import org.example.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SystemAdministratorService {

    private final JpaCarRepository carRepository;

    private final JpaPartRepository partRepository;

    private final JpaOrderRepository orderRepository;

    private final JpaTestDriveRequestRepository testDriveRepository;

    private final CarMapper carMapper;

    private final PartMapper partMapper;

    private final OrderMapper orderMapper;

    private final TestDriveRequestMapper testDriveRequestMapper;

    private final AuthorizationService authorizationService;

    public Car saveCar(Car car) {

        authorizationService.checkRole(UserRole.ADMIN);

        return carMapper.toDomain(carRepository.save(carMapper.toEntity(car)));
    }

    public List<Car> getAllCars() {

        authorizationService.checkRole(UserRole.ADMIN);

        return carRepository.findAll().stream()
                .map(carMapper::toDomain)
                .toList();
    }

    public void deleteCar(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        carRepository.deleteById(id);
    }

    public Part savePart(Part part) {

        authorizationService.checkRole(UserRole.ADMIN);

        return partMapper.toDomain(partRepository.save(partMapper.toEntity(part)));
    }

    public List<Part> getAllParts() {

        authorizationService.checkRole(UserRole.ADMIN);

        return partRepository.findAll().stream()
                .map(partMapper::toDomain)
                .toList();
    }

    public void deletePart(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        partRepository.deleteById(id);
    }

    public Order saveOrder(Order order) {

        authorizationService.checkRole(UserRole.ADMIN);

        return orderMapper.toDomain(orderRepository.save(orderMapper.toEntity(order)));
    }

    public List<Order> getAllOrders() {

        authorizationService.checkRole(UserRole.ADMIN);

        return orderRepository.findAll().stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    public void deleteOrder(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        orderRepository.deleteById(id);
    }

    public TestDriveRequest saveTestDriveRequest(TestDriveRequest request) {

        authorizationService.checkRole(UserRole.ADMIN);

        return testDriveRequestMapper.toDomain(testDriveRepository.save(testDriveRequestMapper.toEntity(request)));
    }

    public List<TestDriveRequest> getAllTestDriveRequests() {

        authorizationService.checkRole(UserRole.ADMIN);

        return testDriveRepository.findAll().stream()
                .map(testDriveRequestMapper::toDomain)
                .toList();
    }

    public void deleteTestDriveRequest(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        testDriveRepository.deleteById(id);
    }
}