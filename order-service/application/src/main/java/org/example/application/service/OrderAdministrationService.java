package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.order.Order;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.mapper.*;
import org.example.infrastructure.persistence.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderAdministrationService {

    private final JpaOrderRepository orderRepository;

    private final JpaTestDriveRequestRepository testDriveRepository;

    private final OrderMapper orderMapper;

    private final TestDriveRequestMapper testDriveRequestMapper;

    private final AuthorizationService authorizationService;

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