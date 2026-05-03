package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.contracts.car.CarFilter;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.user.UserRole;
import org.example.infrastructure.entity.CarEntity;
import org.example.infrastructure.mapper.CarMapper;
import org.example.infrastructure.mapper.CarModelMapper;
import org.example.infrastructure.repository.JpaCarModelRepository;
import org.example.infrastructure.repository.JpaCarRepository;
import org.example.infrastructure.specification.CarSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarService {

    private final JpaCarRepository carRepository;

    private final JpaCarModelRepository carModelRepository;

    private final CarMapper carMapper;

    private final CarModelMapper carModelMapper;

    private final AuthorizationService authorizationService;

    public Car getCarById(UUID carId) {

        authorizationService.checkAuthenticated();

        CarEntity entity = carRepository.findById(carId).orElseThrow(() -> new EntityNotFoundException("Car not found"));

        return carMapper.toDomain(entity);
    }

    public List<Car> filterCars(CarFilter filter) {

        authorizationService.checkAuthenticated();

        Specification<CarEntity> spec = Specification
                .where(CarSpecification.isAvailable())
                .and(CarSpecification.hasBrand(filter.getBrand()))
                .and(CarSpecification.hasModel(filter.getModel()))
                .and(CarSpecification.hasColor(filter.getColor()))
                .and(CarSpecification.hasBodyType(filter.getBodyType()))
                .and(CarSpecification.hasFuelType(filter.getFuelType()))
                .and(CarSpecification.hasTransmissionType(filter.getTransmissionType()))
                .and(CarSpecification.hasDriveType(filter.getDriveType()))
                .and(CarSpecification.minPower(filter.getMinPower()))
                .and(CarSpecification.maxPower(filter.getMaxPower()))
                .and(CarSpecification.minEngineVolume(filter.getMinEngineVolume()))
                .and(CarSpecification.maxEngineVolume(filter.getMaxEngineVolume()))
                .and(CarSpecification.minPrice(filter.getMinPrice()))
                .and(CarSpecification.maxPrice(filter.getMaxPrice()))
                .and(CarSpecification.hasPart(filter.getPartId()));

        return carRepository.findAll(spec)
                .stream()
                .map(carMapper::toDomain)
                .toList();
    }

    public Car add(UUID carModelId, String color) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        CarModel model = carModelRepository.findById(carModelId)
                .map(carModelMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found"));

        Car car = new Car(
                UUID.randomUUID(),
                model,
                color,
                true,
                false
        );

        CarEntity entity = carMapper.toEntity(car);
        CarEntity saved = carRepository.save(entity);

        return carMapper.toDomain(saved);
    }

    public void addCarToTestDriveList(UUID carId) {

        authorizationService.checkRole(UserRole.WAREHOUSE_ADMIN, UserRole.ADMIN);

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));
    }

    public void removeCarFromTestDriveList(UUID carId) {

        authorizationService.checkRole(UserRole.WAREHOUSE_ADMIN, UserRole.ADMIN);

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));
    }
}
