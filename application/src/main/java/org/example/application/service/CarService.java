package org.example.application.service;

import org.example.contracts.car.CarFilter;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.application.repository.CarRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public Car getCarById(UUID carId) {
        return carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));
    }

    public List<Car> getAvailableCars() {
        return carRepository.findAll().stream()
                .filter(Car::isAvailable)
                .toList();
    }

    public List<Car> filterCars(CarFilter filter) {

        List<Predicate<Car>> predicates = new ArrayList<>();
        predicates.add(Car::isAvailable);

        if (filter.getBrand() != null) {
            predicates.add(car -> car.getModel().getBrand().getName().equalsIgnoreCase(filter.getBrand()));
        }

        if (filter.getModel() != null) {
            predicates.add(car -> car.getModel().getName().equalsIgnoreCase(filter.getModel()));
        }

        if (filter.getColor() != null) {
            predicates.add(car -> car.getColor().equalsIgnoreCase(filter.getColor()));
        }

        if (filter.getBodyType() != null) {
            predicates.add(car -> car.getModel().getBodyType().equalsIgnoreCase(filter.getBodyType()));
        }

        if (filter.getFuelType() != null) {
            predicates.add(car -> car.getModel().getFuelType().equalsIgnoreCase(filter.getFuelType()));
        }

        if (filter.getTransmissionType() != null) {
            predicates.add(car -> car.getModel().getTransmissionType().equalsIgnoreCase(filter.getTransmissionType()));
        }

        if (filter.getDriveType() != null) {
            predicates.add(car -> car.getModel().getDriveType().equalsIgnoreCase(filter.getDriveType()));
        }

        if (filter.getMinPower() != null) {
            predicates.add(car -> car.getModel().getEnginePower() >= filter.getMinPower());
        }

        if (filter.getMaxPower() != null) {
            predicates.add(car -> car.getModel().getEnginePower() <= filter.getMaxPower());
        }

        if (filter.getMinEngineVolume() != null) {
            predicates.add(car -> car.getModel().getEngineVolume() >= filter.getMinEngineVolume());
        }

        if (filter.getMaxEngineVolume() != null) {
            predicates.add(car -> car.getModel().getEngineVolume() <= filter.getMaxEngineVolume());
        }

        if (filter.getMinPrice() != null) {
            predicates.add(car -> car.getModel().getBasePrice().compareTo(filter.getMinPrice()) >= 0);
        }

        if (filter.getMaxPrice() != null) {
            predicates.add(car -> car.getModel().getBasePrice().compareTo(filter.getMaxPrice()) <= 0);
        }

        return carRepository.findAll()
                .stream()
                .filter(car -> predicates.stream().allMatch(p -> p.test(car)))
                .toList();
    }
}
