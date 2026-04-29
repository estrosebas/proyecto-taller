package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Appointment;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @EntityGraph(attributePaths = {
        "branch",
        "customer",
        "vehicle",
        "vehicle.model",
        "vehicle.model.brand",
        "service",
        "assignedUser"
    })
    Page<Appointment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {
        "branch",
        "customer",
        "vehicle",
        "vehicle.model",
        "vehicle.model.brand",
        "service",
        "assignedUser"
    })
    Optional<Appointment> findById(Long id);
}
