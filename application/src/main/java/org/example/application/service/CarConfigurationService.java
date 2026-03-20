package org.example.application.service;

import org.example.application.mapper.CarModelMapper;
import org.example.contracts.dto.CarModelDto;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.domain.model.Money;
import org.example.application.repository.CarModelRepository;
import org.example.domain.exception.EntityNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

public class CarConfigurationService {

    private final CarModelRepository repository;

    public CarConfigurationService(CarModelRepository repository) {
        this.repository = repository;
    }

    public List<CarModelDto> getAllModels() {
        return repository.findAll()
                .stream()
                .map(CarModelMapper::toDto)
                .collect(Collectors.toList());
    }

    public CarConfigurationModel getModel(String name) {
        CarConfigurationModel model = repository.findByName(name);

        if (model == null) {
            throw new EntityNotFoundException("Car model not found: " + name);
        }

        return model;
    }

    public CarConfiguration createConfiguration(CarConfigurationModel model) {
        return new CarConfiguration(model);
    }

    public void selectOptions(CarConfiguration configuration, ComponentOption option) {
        configuration.selectOption(option);
    }

    public Money calculateTotalPrice(CarConfiguration configuration) {
        return configuration.calculateTotalPrice();
    }
}
