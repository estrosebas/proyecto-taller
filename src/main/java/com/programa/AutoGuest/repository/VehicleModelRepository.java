package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.VehicleModel;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleModelRepository extends JpaRepository<VehicleModel, Long> {

    @EntityGraph(attributePaths = "brand")
    Page<VehicleModel> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "brand")
    Optional<VehicleModel> findById(Long id);
}
