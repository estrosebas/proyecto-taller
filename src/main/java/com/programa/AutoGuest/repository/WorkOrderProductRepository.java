package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.WorkOrderProduct;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkOrderProductRepository extends JpaRepository<WorkOrderProduct, Long> {

    @EntityGraph(attributePaths = {"workOrder", "product", "warehouse"})
    List<WorkOrderProduct> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"workOrder", "product", "warehouse"})
    Page<WorkOrderProduct> findAllByOrderByIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"workOrder", "product", "warehouse"})
    List<WorkOrderProduct> findByWorkOrderIdOrderById(Long workOrderId);

    @EntityGraph(attributePaths = {"workOrder", "product", "warehouse"})
    List<WorkOrderProduct> findByWorkOrderIdIn(Collection<Long> workOrderIds);

    boolean existsByWorkOrderId(Long workOrderId);

    @EntityGraph(attributePaths = {"workOrder", "product", "warehouse"})
    @Query("select item from WorkOrderProduct item where item.id = :id")
    Optional<WorkOrderProduct> findDetailedById(@Param("id") Long id);
}
