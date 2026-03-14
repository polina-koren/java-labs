package org.example.infrastructure.persistence;

import org.example.domain.car.Car;
import org.example.application.repository.CarRepository;

import java.util.*;

public class InMemoryCarRepository implements CarRepository {

    private final Map<UUID, Car> storage = new HashMap<>();

    @Override
    public Car save(Car car) {
        storage.put(car.getId(), car);
        return car;
    }

    @Override
    public Optional<Car> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Car> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }
}
