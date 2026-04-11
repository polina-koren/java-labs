package org.example.infrastructure.persistence.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.infrastructure.persistence.entity.BrandEntity;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.UUID;

public class CarSpecification {

    public static Specification<CarEntity> isAvailable() {

        return (root, query, cb) -> cb.isTrue(root.get("available"));
    }

    public static Specification<CarEntity> hasBrand(String brandName) {

        return (root, query, cb) -> {
            if (brandName == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model", JoinType.INNER);
            Join<CarModelEntity, BrandEntity> brand = model.join("brand", JoinType.INNER);

            return cb.equal(cb.lower(brand.get("name")), brandName.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasModel(String modelName) {

        return (root, query, cb) -> {
            if (modelName == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model", JoinType.INNER);

            return cb.equal(cb.lower(model.get("name")), modelName.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasColor(String color) {

        return (root, query, cb) -> {
            if (color == null) return null;

            return cb.equal(cb.lower(root.get("color")), color.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasBodyType(String bodyType) {

        return (root, query, cb) -> {
            if (bodyType == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.equal(cb.lower(model.get("bodyType")), bodyType.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasFuelType(String fuelType) {

        return (root, query, cb) -> {
            if (fuelType == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.equal(cb.lower(model.get("fuelType")), fuelType.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasTransmissionType(String transmissionType) {

        return (root, query, cb) -> {
            if (transmissionType == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.equal(cb.lower(model.get("transmissionType")), transmissionType.toLowerCase());
        };
    }

    public static Specification<CarEntity> hasDriveType(String driveType) {

        return (root, query, cb) -> {
            if (driveType == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.equal(cb.lower(model.get("driveType")), driveType.toLowerCase());
        };
    }

    public static Specification<CarEntity> minPower(Integer minPower) {

        return (root, query, cb) -> {
            if (minPower == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.greaterThanOrEqualTo(model.get("enginePower"), minPower);
        };
    }

    public static Specification<CarEntity> maxPower(Integer maxPower) {

        return (root, query, cb) -> {
            if (maxPower == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.lessThanOrEqualTo(model.get("enginePower"), maxPower);
        };
    }

    public static Specification<CarEntity> minEngineVolume(Double minEngineVolume) {

        return (root, query, cb) -> {
            if (minEngineVolume == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.greaterThanOrEqualTo(model.get("engineVolume"), minEngineVolume);
        };
    }

    public static Specification<CarEntity> maxEngineVolume(Double maxEngineVolume) {

        return (root, query, cb) -> {
            if (maxEngineVolume == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.lessThanOrEqualTo(model.get("engineVolume"), maxEngineVolume);
        };
    }

    public static Specification<CarEntity> minPrice(BigDecimal minPrice) {

        return (root, query, cb) -> {
            if (minPrice == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.greaterThanOrEqualTo(model.get("basePrice"), minPrice);
        };
    }

    public static Specification<CarEntity> maxPrice(BigDecimal maxPrice) {

        return (root, query, cb) -> {
            if (maxPrice == null) return null;

            Join<CarEntity, CarModelEntity> model = root.join("model");

            return cb.lessThanOrEqualTo(model.get("basePrice"), maxPrice);
        };
    }

    public static Specification<CarEntity> hasPart(UUID partId) {

        return (root, query, cb) -> {
            if (partId == null) return null;

            query.distinct(true);

            Join<Object, Object> parts = root.join("parts");

            return cb.equal(parts.get("id"), partId);
        };
    }
}
