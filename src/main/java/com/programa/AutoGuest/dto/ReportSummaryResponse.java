package com.programa.AutoGuest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record ReportSummaryResponse(
    LocalDate startDate,
    LocalDate endDate,
    long completedServices,
    long pendingServices,
    BigDecimal totalIncome,
    long totalCustomers,
    long activeVehicles,
    List<HistoryItemResponse> performedServices,
    List<String> attendedCustomers,
    List<String> attendedVehicles,
    List<ServiceFrequencyResponse> commonServices,
    List<CustomerServiceCountResponse> topCustomers,
    List<VehicleMaintenanceCountResponse> topVehicles,
    String observations
) {
    public ReportSummaryResponse {
        Objects.requireNonNull(startDate, "La fecha de inicio del reporte es obligatoria.");
        Objects.requireNonNull(endDate, "La fecha de fin del reporte es obligatoria.");
        totalIncome = totalIncome != null ? totalIncome : BigDecimal.ZERO;
        performedServices = copyOrEmpty(performedServices);
        attendedCustomers = copyOrEmpty(attendedCustomers);
        attendedVehicles = copyOrEmpty(attendedVehicles);
        commonServices = copyOrEmpty(commonServices);
        topCustomers = copyOrEmpty(topCustomers);
        topVehicles = copyOrEmpty(topVehicles);
        observations = observations != null ? observations.trim() : "";
    }

    private static <T> List<T> copyOrEmpty(List<T> values) {
        return values != null ? List.copyOf(values) : List.of();
    }
}
