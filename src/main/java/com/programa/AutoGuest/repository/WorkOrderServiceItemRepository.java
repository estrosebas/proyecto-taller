package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.dto.ServiceFrequencyResponse;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkOrderServiceItemRepository extends JpaRepository<WorkOrderServiceItem, Long> {

    @EntityGraph(attributePaths = {"workOrder", "service", "technician"})
    List<WorkOrderServiceItem> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"workOrder", "service", "technician"})
    Page<WorkOrderServiceItem> findAllByOrderByIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"workOrder", "service", "technician"})
    List<WorkOrderServiceItem> findByWorkOrderIdOrderById(Long workOrderId);

    @EntityGraph(attributePaths = {"workOrder", "service", "technician"})
    List<WorkOrderServiceItem> findByWorkOrderIdIn(Collection<Long> workOrderIds);

    boolean existsByWorkOrderId(Long workOrderId);

    @EntityGraph(attributePaths = {"workOrder", "service", "technician"})
    @Query("select item from WorkOrderServiceItem item where item.id = :id")
    Optional<WorkOrderServiceItem> findDetailedById(@Param("id") Long id);

    @Query("""
        select new com.programa.AutoGuest.dto.ServiceFrequencyResponse(s.name, count(item.id))
        from WorkOrderServiceItem item
        join item.workOrder w
        join item.service s
        where w.status = :status
          and w.completedAt between :fromDate and :toDate
        group by s.name
        order by count(item.id) desc
        """)
    List<ServiceFrequencyResponse> findMostFrequentServices(
        @Param("status") WorkOrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );
}
