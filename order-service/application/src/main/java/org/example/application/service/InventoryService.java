package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.part.Part;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.PartEntity;
import org.example.infrastructure.persistence.mapper.CarMapper;
import org.example.infrastructure.persistence.mapper.PartMapper;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.example.infrastructure.persistence.repository.JpaPartRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final JpaCarRepository carRepository;

    private final JpaPartRepository partRepository;

    private final CarMapper carMapper;

    private final PartMapper partMapper;

    private final AuthorizationService authorizationService;

    public Car addCar(Car car) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        CarEntity entity = carMapper.toEntity(car);
        CarEntity saved = carRepository.save(entity);
        return carMapper.toDomain(saved);
    }

    public Part addPart(Part part) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        if (part == null) {
            throw new IllegalArgumentException("Part cannot be null");
        }

        PartEntity entity = partMapper.toEntity(part);
        PartEntity saved = partRepository.save(entity);
        return partMapper.toDomain(saved);
    }

    public List<Car> getAllCars() {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN, UserRole.MANAGER);

        return carRepository.findAll()
                .stream()
                .map(carMapper::toDomain)
                .toList();
    }

    public List<Part> getAllParts() {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        return partRepository.findAll()
                .stream()
                .map(partMapper::toDomain)
                .toList();
    }

    public Car getCarById(UUID carId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN, UserRole.MANAGER);

        return carRepository.findById(carId)
                .map(carMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));
    }

    public Part getPartById(UUID partId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        return partRepository.findById(partId)
                .map(partMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Part not found"));
    }

    public Car updateCar(Car car) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        carRepository.findById(car.getId())
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        CarEntity saved = carRepository.save(carMapper.toEntity(car));
        return carMapper.toDomain(saved);
    }

    public Part updatePart(Part part) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        if (part == null) {
            throw new IllegalArgumentException("Part cannot be null");
        }

        partRepository.findById(part.getId())
                .orElseThrow(() -> new EntityNotFoundException("Part not found"));

        PartEntity saved = partRepository.save(partMapper.toEntity(part));
        return partMapper.toDomain(saved);
    }
}
