package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.dto.CustomerServiceCountResponse;
import com.programa.AutoGuest.dto.VehicleMaintenanceCountResponse;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import java.math.BigDecimal;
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

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    long countByStatus(WorkOrderStatus status);

    long countByStatusIn(Collection<WorkOrderStatus> statuses);

    boolean existsByCustomerId(Long customerId);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    List<WorkOrder> findAllByOrderByReceptionDateDesc();

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    Page<WorkOrder> findAllByOrderByReceptionDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    List<WorkOrder> findTop10ByOrderByReceptionDateDesc();

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    @Query("select w from WorkOrder w where w.id = :id")
    Optional<WorkOrder> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    List<WorkOrder> findByStatusOrderByReceptionDateDesc(WorkOrderStatus status);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    List<WorkOrder> findByVehicleIdOrderByReceptionDateDesc(Long vehicleId);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    Page<WorkOrder> findByVehicleIdOrderByReceptionDateDesc(Long vehicleId, Pageable pageable);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByOrderNumber(String orderNumber);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    @Query("""
        select distinct w
        from WorkOrder w
        left join WorkOrderServiceItem item on item.workOrder = w
        where (:status is null or w.status = :status)
          and (:customerId is null or w.customer.id = :customerId)
          and (:plate is null or :plate = '' or lower(w.vehicle.plate) like lower(concat('%', :plate, '%')))
          and (:serviceId is null or item.service.id = :serviceId)
          and (:fromDate is null or w.completedAt >= :fromDate)
          and (:toDate is null or w.completedAt <= :toDate)
        order by w.completedAt desc
        """)
    List<WorkOrder> search(
        @Param("status") WorkOrderStatus status,
        @Param("customerId") Long customerId,
        @Param("plate") String plate,
        @Param("serviceId") Long serviceId,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    @Query(
        value = """
            select distinct w
            from WorkOrder w
            left join WorkOrderServiceItem item on item.workOrder = w
            where (:status is null or w.status = :status)
              and (:customerId is null or w.customer.id = :customerId)
              and (:plate is null or :plate = '' or lower(w.vehicle.plate) like lower(concat('%', :plate, '%')))
              and (:serviceId is null or item.service.id = :serviceId)
              and (:fromDate is null or w.completedAt >= :fromDate)
              and (:toDate is null or w.completedAt <= :toDate)
            """,
        countQuery = """
            select count(distinct w)
            from WorkOrder w
            left join WorkOrderServiceItem item on item.workOrder = w
            where (:status is null or w.status = :status)
              and (:customerId is null or w.customer.id = :customerId)
              and (:plate is null or :plate = '' or lower(w.vehicle.plate) like lower(concat('%', :plate, '%')))
              and (:serviceId is null or item.service.id = :serviceId)
              and (:fromDate is null or w.completedAt >= :fromDate)
              and (:toDate is null or w.completedAt <= :toDate)
            """
    )
    Page<WorkOrder> search(
        @Param("status") WorkOrderStatus status,
        @Param("customerId") Long customerId,
        @Param("plate") String plate,
        @Param("serviceId") Long serviceId,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        Pageable pageable
    );

    @Query("""
        select count(w)
        from WorkOrder w
        where w.status in :statuses
          and w.receptionDate between :fromDate and :toDate
        """)
    long countByStatusesBetween(
        @Param("statuses") Collection<WorkOrderStatus> statuses,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.model", "vehicle.model.brand", "assignedUser"})
    @Query("""
        select distinct w
        from WorkOrder w
        left join WorkOrderServiceItem item on item.workOrder = w
        where w.status = :status
          and w.completedAt between :fromDate and :toDate
        order by w.completedAt desc
        """)
    List<WorkOrder> findCompletedByCompletedAtBetween(
        @Param("status") WorkOrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );

    @Query("""
        select coalesce(sum(coalesce(w.finalCost, w.grandTotal, w.estimatedCost, 0)), 0)
        from WorkOrder w
        where w.status = :status
          and w.completedAt between :fromDate and :toDate
        """)
    BigDecimal sumIncomeByStatusAndCompletedAtBetween(
        @Param("status") WorkOrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate
    );

    @Query("""
        select new com.programa.AutoGuest.dto.CustomerServiceCountResponse(
            concat(c.firstName, ' ', c.lastName),
            count(w.id)
        )
        from WorkOrder w
        join w.customer c
        where w.status = :status
          and w.completedAt between :fromDate and :toDate
        group by c.id, c.firstName, c.lastName
        order by count(w.id) desc, c.lastName asc, c.firstName asc
        """)
    List<CustomerServiceCountResponse> findCustomersWithMostServices(
        @Param("status") WorkOrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        Pageable pageable
    );

    @Query("""
        select new com.programa.AutoGuest.dto.VehicleMaintenanceCountResponse(
            v.plate,
            concat(b.name, ' ', m.name),
            count(w.id)
        )
        from WorkOrder w
        join w.vehicle v
        join v.model m
        join m.brand b
        where w.status = :status
          and w.completedAt between :fromDate and :toDate
        group by v.id, v.plate, b.name, m.name
        order by count(w.id) desc, v.plate asc
        """)
    List<VehicleMaintenanceCountResponse> findVehiclesWithMostMaintenance(
        @Param("status") WorkOrderStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        Pageable pageable
    );
}
