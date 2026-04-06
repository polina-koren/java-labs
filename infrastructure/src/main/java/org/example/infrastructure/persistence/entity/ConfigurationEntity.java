package org.example.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "configurations")
public class ConfigurationEntity {

    @Id
    private UUID id;

    private String name;
}
