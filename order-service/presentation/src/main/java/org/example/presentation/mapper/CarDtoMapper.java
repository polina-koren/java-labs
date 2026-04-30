package org.example.presentation.mapper;

import org.example.contracts.car.CarFilter;
import org.example.domain.car.Car;
import org.example.presentation.dto.CarFilterRequestDto;
import org.example.presentation.dto.CarResponseDto;
import org.springframework.stereotype.Component;

@Component
public class CarDtoMapper {

    public CarResponseDto toDto(Car car) {

        return new CarResponseDto(
                car.getId(),
                car.getModel().getBrand().getName(),
                car.getModel().getName(),
                car.getColor(),
                car.isAvailable(),
                car.isAvailableForTestDrive()
        );
    }

    public CarFilter toFilter(CarFilterRequestDto dto) {
        CarFilter filter = new CarFilter();
        filter.setBrand(dto.getBrand());
        filter.setModel(dto.getModel());
        filter.setColor(dto.getColor());
        filter.setBodyType(dto.getBodyType());
        filter.setFuelType(dto.getFuelType());
        filter.setTransmissionType(dto.getTransmissionType());
        filter.setDriveType(dto.getDriveType());
        filter.setMinPower(dto.getMinPower());
        filter.setMaxPower(dto.getMaxPower());
        filter.setMinEngineVolume(dto.getMinEngineVolume());
        filter.setMaxEngineVolume(dto.getMaxEngineVolume());
        filter.setMinPrice(dto.getMinPrice() == null ? null : java.math.BigDecimal.valueOf(dto.getMinPrice()));
        filter.setMaxPrice(dto.getMaxPrice() == null ? null : java.math.BigDecimal.valueOf(dto.getMaxPrice()));
        return filter;
    }
}
