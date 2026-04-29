package com.programa.AutoGuest.dto;

import java.util.List;

public record DashboardSummaryResponse(
    long registeredVehicles,
    long activeCustomers,
    long pendingServices,
    long completedServices,
    List<RecentServiceResponse> recentServices
) {
}
