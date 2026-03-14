package org.example.application.repository;

import org.example.domain.model.CarConfigurationModel;

import java.util.List;

public interface CarModelRepository {

    List<CarConfigurationModel> findAll();

    CarConfigurationModel findByName(String name);
}