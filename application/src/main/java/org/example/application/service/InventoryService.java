package org.example.application.service;

import org.example.domain.car.Car;
import org.example.domain.part.Part;
import org.example.application.repository.CarRepository;
import org.example.application.repository.PartRepository;

import java.util.List;
import java.util.UUID;

public class InventoryService {

    private final CarRepository carRepository;
    private final PartRepository partRepository;

    public InventoryService(
            CarRepository carRepository,
            PartRepository partRepository
    ) {
        this.carRepository = carRepository;
        this.partRepository = partRepository;
    }

    public Car addCar(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        return carRepository.save(car);
    }

    public Part addPart(Part part) {
        if (part == null) {
            throw new IllegalArgumentException("Part cannot be null");
        }

        return partRepository.save(part);
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public List<Part> getAllParts() {
        return partRepository.findAll();
    }

    public Car getCarById(UUID carId) {
        return carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));
    }

    public Part getPartById(UUID partId) {
        return partRepository.findById(partId)
                .orElseThrow(() -> new IllegalArgumentException("Part not found"));
    }

    public Car updateCar(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        if (carRepository.findById(car.getId()).isEmpty()) {
            throw new IllegalArgumentException("Car not found");
        }

        return carRepository.save(car);
    }

    public Part updatePart(Part part) {
        if (part == null) {
            throw new IllegalArgumentException("Part cannot be null");
        }

        if (partRepository.findById(part.getId()).isEmpty()) {
            throw new IllegalArgumentException("Part not found");
        }

        return partRepository.save(part);
    }
}
