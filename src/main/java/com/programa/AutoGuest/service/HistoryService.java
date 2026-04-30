package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HistoryService {

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderServiceItemRepository workOrderServiceItemRepository;
    private final WorkOrderResponseMapper mapper;

    public HistoryService(
        WorkOrderRepository workOrderRepository,
        WorkOrderServiceItemRepository workOrderServiceItemRepository,
        WorkOrderResponseMapper mapper
    ) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderServiceItemRepository = workOrderServiceItemRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<HistoryItemResponse> search(
        Long customerId,
        String plate,
        LocalDate from,
        LocalDate to,
        Long serviceId,
        WorkOrderStatus status
    ) {
        if (status != null && status != WorkOrderStatus.COMPLETED) {
            throw new IllegalArgumentException("El historial solo permite consultar servicios completados.");
        }

        List<WorkOrder> workOrders = workOrderRepository.search(
                WorkOrderStatus.COMPLETED,
                customerId,
                plate,
                serviceId,
                startOfDay(from),
                endOfDay(to)
            )
            .stream()
            .toList();
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders);

        return workOrders.stream()
            .map(workOrder -> mapper.toHistoryItem(
                workOrder,
                serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<HistoryItemResponse> search(
        Long customerId,
        String plate,
        LocalDate from,
        LocalDate to,
        Long serviceId,
        WorkOrderStatus status,
        Pageable pageable
    ) {
        if (status != null && status != WorkOrderStatus.COMPLETED) {
            throw new IllegalArgumentException("El historial solo permite consultar servicios completados.");
        }

        Page<WorkOrder> workOrders = workOrderRepository.search(
            WorkOrderStatus.COMPLETED,
            customerId,
            plate,
            serviceId,
            startOfDay(from),
            endOfDay(to),
            pageable
        );
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders.getContent());

        return workOrders.map(workOrder -> mapper.toHistoryItem(
            workOrder,
            serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
        ));
    }

    private LocalDateTime startOfDay(LocalDate date) {
        return date != null ? date.atStartOfDay() : null;
    }

    private LocalDateTime endOfDay(LocalDate date) {
        return date != null ? date.atTime(23, 59, 59) : null;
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
}
