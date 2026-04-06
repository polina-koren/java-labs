package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.domain.model.Money;
import org.example.domain.order.*;
import org.example.domain.user.User;
import org.example.infrastructure.persistence.entity.*;
import org.example.infrastructure.persistence.repository.JpaCarConfigurationModelReporitory;
import org.example.infrastructure.persistence.repository.JpaComponentOptionRepository;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final UserMapper userMapper;

    private final CarMapper carMapper;

    private final CarModelMapper carModelMapper;

    private final JpaCarConfigurationModelReporitory configurationModelRepository;

    private final JpaComponentOptionRepository componentOptionRepository;

    public OrderEntity toEntity(Order order) {
        if (order instanceof StockOrder stockOrder) {
            return toStockOrderEntity(stockOrder);
        }

        if (order instanceof CustomOrder customOrder) {
            return toCustomOrderEntity(customOrder);
        }

        throw new IllegalArgumentException("Unsupported order type: " + order.getClass().getName());
    }

    public Order toDomain(OrderEntity entity) {
        if (entity instanceof StockOrderEntity stockOrderEntity) {
            return toStockOrderDomain(stockOrderEntity);
        }

        if (entity instanceof CustomOrderEntity customOrderEntity) {
            return toCustomOrderDomain(customOrderEntity);
        }

        throw new IllegalArgumentException("Unsupported order entity type: " + entity.getClass().getName());
    }

    private StockOrderEntity toStockOrderEntity(StockOrder order) {
        StockOrderEntity entity = new StockOrderEntity();

        entity.setId(order.getId());
        entity.setClient(userMapper.toEntity(order.getClient()));

        if (order.getManager() != null) {
            entity.setManager(userMapper.toEntity(order.getManager()));
        }

        entity.setCar(carMapper.toEntity(order.getCar()));
        entity.setStatus(order.getStatus());

        return entity;
    }

    private CustomOrderEntity toCustomOrderEntity(CustomOrder order) {
        CustomOrderEntity entity = new CustomOrderEntity();

        entity.setId(order.getId());
        entity.setClient(userMapper.toEntity(order.getClient()));

        if (order.getManager() != null) {
            entity.setManager(userMapper.toEntity(order.getManager()));
        }

        CarConfiguration configuration = order.getConfiguration();
        CarConfigurationModel model = configuration.getConfigurationModel();

        CarConfigurationModelEntity modelEntity = configurationModelRepository
                .findByCarModelName(model.getCarModel().getName())
                .orElseThrow(() -> new IllegalStateException(
                        "Configuration model not found for car model: " + model.getCarModel().getName()
                ));

        entity.setConfigurationModel(modelEntity);

        Set<ComponentOptionEntity> selectedOptions = configuration.getSelectedOptions().values().stream()
                .map(this::findComponentOptionEntity)
                .collect(Collectors.toSet());

        entity.setSelectedOptions(selectedOptions);
        entity.setStatus(order.getStatus());

        return entity;
    }

    private StockOrder toStockOrderDomain(StockOrderEntity entity) {
        User client = userMapper.toDomain(entity.getClient());
        Car car = carMapper.toDomain(entity.getCar());

        StockOrder order = new StockOrder(entity.getId(), client, car);

        if (entity.getManager() != null) {
            order.assignManager(userMapper.toDomain(entity.getManager()));
        }

        restoreStockOrderStatus(order, entity.getStatus());

        return order;
    }

    private CustomOrder toCustomOrderDomain(CustomOrderEntity entity) {
        User client = userMapper.toDomain(entity.getClient());

        CarConfiguration configuration = toConfiguration(entity);

        CustomOrder order = new CustomOrder(entity.getId(), client, configuration);

        if (entity.getManager() != null) {
            order.assignManager(userMapper.toDomain(entity.getManager()));
        }

        restoreCustomOrderStatus(order, entity.getStatus());

        return order;
    }

    private CarConfiguration toConfiguration(CustomOrderEntity entity) {
        CarConfigurationModelEntity modelEntity = entity.getConfigurationModel();

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                carModelMapper.toDomain(modelEntity.getCarModel()),
                modelEntity.getRequiredComponentTypes(),
                modelEntity.getAvailableOptions().stream()
                        .map(this::toComponentOption)
                        .collect(Collectors.toSet())
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);

        for (ComponentOptionEntity optionEntity : entity.getSelectedOptions()) {
            configuration.selectOption(toComponentOption(optionEntity));
        }

        return configuration;
    }

    private ComponentOption toComponentOption(ComponentOptionEntity entity) {
        Set<UUID> compatibleModelIds = entity.getCompatibleModels().stream()
                .map(carModelEntity -> carModelEntity.getId())
                .collect(Collectors.toSet());

        return new ComponentOption(
                entity.getType(),
                entity.getName(),
                new Money(entity.getPriceDelta()),
                compatibleModelIds
        );
    }

    private ComponentOptionEntity findComponentOptionEntity(ComponentOption option) {
        return componentOptionRepository.findAll().stream()
                .filter(entity ->
                        entity.getType() == option.getType()
                                && entity.getName().equals(option.getName())
                                && entity.getPriceDelta().compareTo(option.getPriceDelta().getAmount()) == 0
                )
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Component option not found: " + option.getName()
                ));
    }

    private void restoreStockOrderStatus(StockOrder order, StockOrderStatus status) {
        if (status == null || status == StockOrderStatus.CREATED || status == StockOrderStatus.APPROVED_BY_MANAGER) {
            return;
        }

        if (status == StockOrderStatus.AWAITING_PAYMENT) {
            order.moveToAwaitingPayment();
            return;
        }

        if (status == StockOrderStatus.PAID) {
            order.moveToAwaitingPayment();
            order.pay();
            return;
        }

        if (status == StockOrderStatus.READY_FOR_DELIVERY) {
            order.moveToAwaitingPayment();
            order.pay();
            order.markReadyForDelivery();
            return;
        }

        if (status == StockOrderStatus.COMPLETED) {
            order.moveToAwaitingPayment();
            order.pay();
            order.markReadyForDelivery();
            order.complete();
            return;
        }

        if (status == StockOrderStatus.CANCELLED) {
            order.cancel();
        }
    }

    private void restoreCustomOrderStatus(CustomOrder order, CustomOrderStatus status) {
        if (status == null || status == CustomOrderStatus.CREATED) {
            return;
        }

        if (status == CustomOrderStatus.APPROVED_BY_WAREHOUSE) {
            order.approveByWarehouse();
            return;
        }

        if (status == CustomOrderStatus.AWAITING_PAYMENT) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            return;
        }

        if (status == CustomOrderStatus.PAID) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            return;
        }

        if (status == CustomOrderStatus.AWAITING_CAR_DELIVERY) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            return;
        }

        if (status == CustomOrderStatus.READY_FOR_DELIVERY) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            order.markReadyForDelivery();
            return;
        }

        if (status == CustomOrderStatus.COMPLETED) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            order.markReadyForDelivery();
            order.complete();
            return;
        }

        if (status == CustomOrderStatus.CANCELLED) {
            order.cancel();
        }
    }
}