package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import com.programa.AutoGuest.dto.DashboardSummaryResponse;
import com.programa.AutoGuest.dto.RecentServiceResponse;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private static final List<WorkOrderStatus> PENDING_STATUSES = List.of(
        WorkOrderStatus.PENDING,
        WorkOrderStatus.IN_PROGRESS
    );

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderResponseMapper mapper;

    public DashboardService(
        VehicleRepository vehicleRepository,
        CustomerRepository customerRepository,
        WorkOrderRepository workOrderRepository,
        WorkOrderResponseMapper mapper
    ) {
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.workOrderRepository = workOrderRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        List<RecentServiceResponse> recentServices = workOrderRepository.findTop10ByOrderByReceptionDateDesc()
            .stream()
            .map(mapper::toRecentService)
            .toList();

        return new DashboardSummaryResponse(
            vehicleRepository.count(),
            customerRepository.countActiveWithActivity(),
            workOrderRepository.countByStatusIn(PENDING_STATUSES),
            workOrderRepository.countByStatus(WorkOrderStatus.COMPLETED),
            recentServices
        );
    }
}
