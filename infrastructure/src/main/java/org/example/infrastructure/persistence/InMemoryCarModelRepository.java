package org.example.infrastructure.persistence;

import org.example.domain.model.CarConfigurationModel;
import org.example.application.repository.CarModelRepository;

import java.util.List;
import java.util.ArrayList;

public class InMemoryCarModelRepository implements CarModelRepository {

    private final List<CarConfigurationModel> models = new ArrayList<>();

    public InMemoryCarModelRepository (List<CarConfigurationModel> models) {
        this.models.addAll(models);
    }

    @Override
    public List<CarConfigurationModel> findAll() {
        return models;
    }

    @Override
    public CarConfigurationModel findByName(String name) {
        return models.stream()
                .filter(model -> model.getCarModel().getName().equals(name))
                .findFirst()
                .orElse(null);
    }
}
