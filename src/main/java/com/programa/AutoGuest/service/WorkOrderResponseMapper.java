package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.dto.RecentServiceResponse;
import com.programa.AutoGuest.dto.WorkOrderDetailResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class WorkOrderResponseMapper {

    public RecentServiceResponse toRecentService(WorkOrder workOrder) {
        Vehicle vehicle = workOrder.getVehicle();
        return new RecentServiceResponse(
            workOrder.getOrderNumber(),
            formatVehicle(vehicle),
            vehicle != null ? vehicle.getPlate() : null,
            formatCustomer(workOrder.getCustomer()),
            workOrder.getReceptionDate(),
            workOrder.getStatus().name()
        );
    }

    public HistoryItemResponse toHistoryItem(WorkOrder workOrder) {
        return toHistoryItem(workOrder, List.of());
    }

    public HistoryItemResponse toHistoryItem(WorkOrder workOrder, List<WorkOrderServiceItem> serviceItems) {
        Vehicle vehicle = workOrder.getVehicle();
        return new HistoryItemResponse(
            workOrder.getCompletedAt() != null ? workOrder.getCompletedAt() : workOrder.getReceptionDate(),
            workOrder.getOrderNumber(),
            vehicle != null ? vehicle.getPlate() : null,
            formatVehicle(vehicle),
            formatCustomer(workOrder.getCustomer()),
            resolveDescription(workOrder, serviceItems),
            workOrder.getStatus().name(),
            resolveFinalCost(workOrder),
            workOrder.getNotes()
        );
    }

    public WorkOrderDetailResponse toDetail(WorkOrder workOrder, List<WorkOrderServiceItem> serviceItems) {
        Vehicle vehicle = workOrder.getVehicle();
        return new WorkOrderDetailResponse(
            workOrder.getId(),
            workOrder.getOrderNumber(),
            formatVehicle(vehicle),
            vehicle != null ? vehicle.getPlate() : null,
            formatCustomer(workOrder.getCustomer()),
            workOrder.getReceptionDate(),
            workOrder.getPromisedDate(),
            workOrder.getCompletedAt(),
            workOrder.getStatus().name(),
            formatServiceNames(serviceItems),
            workOrder.getEstimatedCost(),
            resolveFinalCost(workOrder),
            workOrder.getNotes()
        );
    }

    public String formatCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
        return String.join(" ", customer.getFirstName(), customer.getLastName()).trim();
    }

    public String formatVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        VehicleModel model = vehicle.getModel();
        VehicleBrand brand = model != null ? model.getBrand() : null;
        String brandName = brand != null ? brand.getName() : "";
        String modelName = model != null ? model.getName() : "";

        return String.join(" ", brandName, modelName).trim();
    }

    private String resolveDescription(WorkOrder workOrder, List<WorkOrderServiceItem> serviceItems) {
        List<String> serviceNames = formatServiceNames(serviceItems);
        if (!serviceNames.isEmpty()) {
            return String.join(", ", serviceNames);
        }
        if (hasText(workOrder.getDiagnosis())) {
            return workOrder.getDiagnosis();
        }
        if (hasText(workOrder.getCustomerComplaint())) {
            return workOrder.getCustomerComplaint();
        }
        return workOrder.getNotes();
    }

    private List<String> formatServiceNames(List<WorkOrderServiceItem> serviceItems) {
        if (serviceItems == null || serviceItems.isEmpty()) {
            return List.of();
        }
        return serviceItems.stream()
            .map(WorkOrderServiceItem::getService)
            .filter(service -> service != null && hasText(service.getName()))
            .map(service -> service.getName().trim())
            .distinct()
            .toList();
    }

    private BigDecimal resolveFinalCost(WorkOrder workOrder) {
        if (workOrder.getFinalCost() != null) {
            return workOrder.getFinalCost();
        }
        if (workOrder.getGrandTotal() != null) {
            return workOrder.getGrandTotal();
        }
        return workOrder.getEstimatedCost();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
