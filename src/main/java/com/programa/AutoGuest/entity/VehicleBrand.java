package com.programa.AutoGuest.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicle_brands")
public class VehicleBrand extends SoftDeleteAuditableEntity {

    @Column(name = "name", nullable = false, unique = true, length = 80)
    private String name;

    @Override
    public void prepareForSoftDelete() {
        name = releaseUniqueValue(name, 80);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
