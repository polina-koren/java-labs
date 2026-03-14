package org.example.application.repository;

import org.example.domain.car.Car;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository {

    Car save(Car car);

    Optional<Car> findById(UUID id);

    List<Car> findAll();

    void deleteById(UUID id);
}
