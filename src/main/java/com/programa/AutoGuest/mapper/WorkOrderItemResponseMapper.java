package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.WorkOrderProductResponse;
import com.programa.AutoGuest.dto.WorkOrderServiceItemResponse;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import org.springframework.stereotype.Component;

@Component
public class WorkOrderItemResponseMapper {

    public WorkOrderServiceItemResponse toWorkOrderServiceItemResponse(WorkOrderServiceItem item) {
        if (item == null) {
            return null;
        }

        WorkOrder workOrder = item.getWorkOrder();
        com.programa.AutoGuest.entity.Service service = item.getService();
        User technician = item.getTechnician();

        return new WorkOrderServiceItemResponse(
            item.getId(),
            workOrder != null ? workOrder.getId() : null,
            workOrder != null ? workOrder.getOrderNumber() : null,
            service != null ? service.getId() : null,
            service != null ? service.getName() : null,
            technician != null ? technician.getId() : null,
            ResponseFormatters.formatUser(technician),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getDiscount(),
            item.getSubtotal(),
            item.getNotes()
        );
    }

    public WorkOrderProductResponse toWorkOrderProductResponse(WorkOrderProduct item) {
        if (item == null) {
            return null;
        }

        WorkOrder workOrder = item.getWorkOrder();
        Product product = item.getProduct();
        Warehouse warehouse = item.getWarehouse();

        return new WorkOrderProductResponse(
            item.getId(),
            workOrder != null ? workOrder.getId() : null,
            workOrder != null ? workOrder.getOrderNumber() : null,
            product != null ? product.getId() : null,
            product != null ? product.getName() : null,
            product != null ? product.getSku() : null,
            warehouse != null ? warehouse.getId() : null,
            warehouse != null ? warehouse.getName() : null,
            item.getQuantity(),
            item.getUnitPrice(),
            item.getDiscount(),
            item.getSubtotal()
        );
    }
}
