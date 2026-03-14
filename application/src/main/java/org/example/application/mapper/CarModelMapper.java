package org.example.application.mapper;

import org.example.contracts.dto.CarModelDto;
import org.example.contracts.dto.ComponentOptionDto;
import org.example.domain.model.CarConfigurationModel;

import java.util.List;
import java.util.stream.Collectors;

public class CarModelMapper {

    public static CarModelDto toDto(CarConfigurationModel model) {

        List<ComponentOptionDto> options = model.getAvailableOptions()
                .stream()
                .map(option -> new ComponentOptionDto(
                        option.getType().name(),
                        option.getName(),
                        option.getPriceDelta().getAmount().longValue()
                ))
                .collect(Collectors.toList());

        return new CarModelDto(
                model.getCarModel().getName(),
                model.getCarModel().getBasePrice().longValue(),
                options
        );
    }
}
