package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.dto.ReportSummaryResponse;
import com.programa.AutoGuest.dto.ServiceFrequencyResponse;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private static final int TOP_LIMIT = 10;
    private static final String DEFAULT_OBSERVATIONS = "Reporte generado con datos reales del sistema AutoGest.";
    private static final List<WorkOrderStatus> PENDING_STATUSES = List.of(
        WorkOrderStatus.PENDING,
        WorkOrderStatus.IN_PROGRESS
    );

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderServiceItemRepository workOrderServiceItemRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final WorkOrderResponseMapper mapper;

    public ReportService(
        WorkOrderRepository workOrderRepository,
        WorkOrderServiceItemRepository workOrderServiceItemRepository,
        CustomerRepository customerRepository,
        VehicleRepository vehicleRepository,
        WorkOrderResponseMapper mapper
    ) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderServiceItemRepository = workOrderServiceItemRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse weekly() {
        LocalDate today = LocalDate.now();
        return build(today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)), today);
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse monthly() {
        LocalDate today = LocalDate.now();
        return build(today.withDayOfMonth(1), today);
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse build(LocalDate startDate, LocalDate endDate) {
        ReportDateRange range = resolveRange(startDate, endDate);

        List<WorkOrder> completedWorkOrders = workOrderRepository.findCompletedByCompletedAtBetween(
            WorkOrderStatus.COMPLETED,
            range.fromDate(),
            range.toDate()
        );
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(completedWorkOrders);
        List<HistoryItemResponse> performedServices = completedWorkOrders.stream()
            .map(workOrder -> mapper.toHistoryItem(
                workOrder,
                serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
            ))
            .toList();

        List<ServiceFrequencyResponse> commonServices = workOrderServiceItemRepository.findMostFrequentServices(
            WorkOrderStatus.COMPLETED,
            range.fromDate(),
            range.toDate()
        );

        return new ReportSummaryResponse(
            range.startDate(),
            range.endDate(),
            completedWorkOrders.size(),
            workOrderRepository.countByStatusesBetween(PENDING_STATUSES, range.fromDate(), range.toDate()),
            defaultAmount(workOrderRepository.sumIncomeByStatusAndCompletedAtBetween(WorkOrderStatus.COMPLETED, range.fromDate(), range.toDate())),
            customerRepository.count(),
            vehicleRepository.count(),
            performedServices,
            distinctSorted(performedServices.stream().map(HistoryItemResponse::customer).toList()),
            distinctSorted(performedServices.stream().map(HistoryItemResponse::plate).toList()),
            commonServices,
            workOrderRepository.findCustomersWithMostServices(WorkOrderStatus.COMPLETED, range.fromDate(), range.toDate(), PageRequest.of(0, TOP_LIMIT)),
            workOrderRepository.findVehiclesWithMostMaintenance(WorkOrderStatus.COMPLETED, range.fromDate(), range.toDate(), PageRequest.of(0, TOP_LIMIT)),
            DEFAULT_OBSERVATIONS
        );
    }

    private ReportDateRange resolveRange(LocalDate startDate, LocalDate endDate) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.withDayOfMonth(1);

        if (effectiveStart.isAfter(effectiveEnd)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la fecha de fin.");
        }

        return new ReportDateRange(
            effectiveStart,
            effectiveEnd,
            effectiveStart.atStartOfDay(),
            effectiveEnd.atTime(23, 59, 59)
        );
    }

    private List<String> distinctSorted(List<String> values) {
        return values.stream()
            .filter(value -> value != null && !value.isBlank())
            .map(String::trim)
            .distinct()
            .sorted()
            .toList();
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount != null ? amount : BigDecimal.ZERO;
    }

    private Map<Long, List<WorkOrderServiceItem>> findServiceItemsByWorkOrder(List<WorkOrder> workOrders) {
        List<Long> ids = workOrders.stream()
            .map(WorkOrder::getId)
            .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        return workOrderServiceItemRepository.findByWorkOrderIdIn(ids)
            .stream()
            .collect(Collectors.groupingBy(item -> item.getWorkOrder().getId()));
    }

    private record ReportDateRange(
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime fromDate,
        LocalDateTime toDate
    ) {
    }
}
