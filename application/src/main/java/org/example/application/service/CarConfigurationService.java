package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.domain.exception.EntityNotFoundException;
import org.example.infrastructure.persistence.mapper.CarConfigurationModelMapper;
import org.example.infrastructure.persistence.repository.JpaCarConfigurationModelReporitory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarConfigurationService {

    private final JpaCarConfigurationModelReporitory repository;

    private final CarConfigurationModelMapper mapper;

    private final AuthorizationService authorizationService;

    public List<CarConfigurationModel> getAllModels() {

        authorizationService.checkAuthenticated();

        return repository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    public CarConfigurationModel getModel(String name) {

        authorizationService.checkAuthenticated();

        return repository.findByCarModelName(name)
                .map(mapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + name));
    }

    public CarConfiguration createConfiguration(CarConfigurationModel model) {

        authorizationService.checkAuthenticated();

        return new CarConfiguration(model);
    }

    public void selectOptions(CarConfiguration configuration, ComponentOption option) {

        authorizationService.checkAuthenticated();

        configuration.selectOption(option);
    }
}
