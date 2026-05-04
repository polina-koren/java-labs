package org.example.infrastructure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.assembly.SourceOrderType;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "assembly_orders")
@Getter
@Setter
public class AssemblyOrderEntity extends BaseEntity {

    @Column(name = "source_order_id",  nullable = false)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_order_type", nullable = false)
    private SourceOrderType sourceOrderType;

    @ManyToOne
    @JoinColumn(name = "car_id")
    private CarEntity car;

    @ManyToOne
    @JoinColumn(name = "car_model_id")
    private CarModelEntity carModel;

    @ManyToMany
    @JoinTable(
            name = "assembly_order_required_components",
            joinColumns =  @JoinColumn(name = "assembly_order_id"),
            inverseJoinColumns = @JoinColumn(name = "component_option_id")
    )
    private Set<ComponentOptionEntity> requiredComponentIds = new HashSet<>();

    @Column(name = "warehouse_employee_id")
    private String warehouseEmployeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssemblyOrderStatus status;
}
