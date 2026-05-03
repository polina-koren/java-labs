package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.part.Part;
import org.example.domain.user.UserRole;
import org.example.infrastructure.mapper.CarMapper;
import org.example.infrastructure.mapper.PartMapper;
import org.example.infrastructure.repository.JpaCarRepository;
import org.example.infrastructure.repository.JpaPartRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageAdministrationService {

    private final JpaCarRepository carRepository;

    private final JpaPartRepository partRepository;

    private final CarMapper carMapper;

    private final PartMapper partMapper;

    private final AuthorizationService authorizationService;

    public List<Car> getAllCars() {

        authorizationService.checkRole(UserRole.ADMIN);

        return carRepository.findAll().stream()
                .map(carMapper::toDomain)
                .toList();
    }

    public Car saveCar(Car car) {

        authorizationService.checkRole(UserRole.ADMIN);

        return carMapper.toDomain(carRepository.save(carMapper.toEntity(car)));
    }

    public void deleteCar(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        carRepository.deleteById(id);
    }

    public List<Part> getAllParts() {

        authorizationService.checkRole(UserRole.ADMIN);

        return partRepository.findAll().stream()
                .map(partMapper::toDomain)
                .toList();
    }

    public Part savePart(Part part) {

        authorizationService.checkRole(UserRole.ADMIN);

        return partMapper.toDomain(partRepository.save(partMapper.toEntity(part)));
    }

    public void deletePart(UUID id) {

        authorizationService.checkRole(UserRole.ADMIN);

        partRepository.deleteById(id);
    }
}
