package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.InventoryItem;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    @EntityGraph(attributePaths = {"product", "warehouse"})
    Page<InventoryItem> findAllByOrderByIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"product", "warehouse"})
    Optional<InventoryItem> findDetailedById(Long id);

    boolean existsByProductIdAndWarehouseId(Long productId, Long warehouseId);

    boolean existsByProductIdAndWarehouseIdAndIdNot(Long productId, Long warehouseId, Long id);
}
