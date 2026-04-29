package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Warehouse;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    @EntityGraph(attributePaths = {"branch"})
    Page<Warehouse> findAllByOrderByNameAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"branch"})
    Optional<Warehouse> findDetailedById(Long id);
}
