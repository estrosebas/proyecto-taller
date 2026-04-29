package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.AppointmentResponse;
import com.programa.AutoGuest.dto.BranchResponse;
import com.programa.AutoGuest.dto.CompanyConfigResponse;
import com.programa.AutoGuest.dto.CustomerResponse;
import com.programa.AutoGuest.dto.InventoryItemResponse;
import com.programa.AutoGuest.dto.InvoiceItemResponse;
import com.programa.AutoGuest.dto.InvoiceResponse;
import com.programa.AutoGuest.dto.PaymentResponse;
import com.programa.AutoGuest.dto.ProductCategoryResponse;
import com.programa.AutoGuest.dto.ProductResponse;
import com.programa.AutoGuest.dto.RoleResponse;
import com.programa.AutoGuest.dto.ServiceCategoryResponse;
import com.programa.AutoGuest.dto.ServiceResponse;
import com.programa.AutoGuest.dto.SupplierResponse;
import com.programa.AutoGuest.dto.UserResponse;
import com.programa.AutoGuest.dto.VehicleBrandResponse;
import com.programa.AutoGuest.dto.VehicleModelResponse;
import com.programa.AutoGuest.dto.VehicleResponse;
import com.programa.AutoGuest.dto.WarehouseResponse;
import com.programa.AutoGuest.dto.WorkOrderProductResponse;
import com.programa.AutoGuest.dto.WorkOrderServiceItemResponse;
import com.programa.AutoGuest.entity.Appointment;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.CompanyConfig;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.InventoryItem;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.InvoiceItem;
import com.programa.AutoGuest.entity.Payment;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.entity.Role;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.VehicleBrand;
import com.programa.AutoGuest.entity.VehicleModel;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class AutoGestResponseMapper {

    public CustomerResponse toCustomerResponse(Customer customer) {
        if (customer == null) {
            return null;
        }

        return new CustomerResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            formatCustomer(customer),
            customer.getDocumentNumber(),
            customer.getPhone(),
            customer.getEmail(),
            customer.getAddress(),
            customer.getActive(),
            customer.getNotes()
        );
    }

    public VehicleResponse toVehicleResponse(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        Customer customer = vehicle.getCustomer();
        VehicleModel model = vehicle.getModel();
        VehicleBrand brand = model != null ? model.getBrand() : null;

        return new VehicleResponse(
            vehicle.getId(),
            vehicle.getPlate(),
            customer != null ? customer.getId() : null,
            formatCustomer(customer),
            model != null ? model.getId() : null,
            model != null ? model.getName() : null,
            brand != null ? brand.getId() : null,
            brand != null ? brand.getName() : null,
            vehicle.getManufactureYear(),
            vehicle.getColor(),
            vehicle.getMileage(),
            vehicle.getFuelType(),
            vehicle.getVin(),
            vehicle.getEngineNumber(),
            vehicle.getNotes()
        );
    }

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
            formatUser(technician),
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

    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        Role role = user.getRole();
        Branch branch = user.getBranch();

        return new UserResponse(
            user.getId(),
            role != null ? role.getId() : null,
            role != null ? role.getName() : null,
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            user.getFirstName(),
            user.getLastName(),
            formatUser(user),
            user.getDocumentNumber(),
            user.getPhone(),
            user.getEmail(),
            user.getStatus(),
            user.getHireDate()
        );
    }

    public WarehouseResponse toWarehouseResponse(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }

        Branch branch = warehouse.getBranch();

        return new WarehouseResponse(
            warehouse.getId(),
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            warehouse.getName(),
            warehouse.getDescription(),
            warehouse.getActive()
        );
    }

    public InvoiceResponse toInvoiceResponse(Invoice invoice) {
        if (invoice == null) {
            return null;
        }

        WorkOrder workOrder = invoice.getWorkOrder();
        Customer customer = invoice.getCustomer();

        return new InvoiceResponse(
            invoice.getId(),
            workOrder != null ? workOrder.getId() : null,
            workOrder != null ? workOrder.getOrderNumber() : null,
            customer != null ? customer.getId() : null,
            formatCustomer(customer),
            invoice.getInvoiceNumber(),
            invoice.getIssueDate(),
            invoice.getDueDate(),
            invoice.getStatus(),
            invoice.getSubtotal(),
            invoice.getDiscountTotal(),
            invoice.getTaxTotal(),
            invoice.getTotal(),
            invoice.getNotes()
        );
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) {
            return null;
        }

        Invoice invoice = payment.getInvoice();

        return new PaymentResponse(
            payment.getId(),
            invoice != null ? invoice.getId() : null,
            invoice != null ? invoice.getInvoiceNumber() : null,
            payment.getPaymentDate(),
            payment.getMethod(),
            payment.getStatus(),
            payment.getAmount(),
            payment.getReferenceNumber(),
            payment.getNotes()
        );
    }

    public InventoryItemResponse toInventoryItemResponse(InventoryItem item) {
        if (item == null) {
            return null;
        }

        Product product = item.getProduct();
        Warehouse warehouse = item.getWarehouse();

        return new InventoryItemResponse(
            item.getId(),
            product != null ? product.getId() : null,
            product != null ? product.getName() : null,
            product != null ? product.getSku() : null,
            warehouse != null ? warehouse.getId() : null,
            warehouse != null ? warehouse.getName() : null,
            item.getQuantity(),
            item.getReservedQuantity(),
            item.getQuantity().subtract(item.getReservedQuantity()),
            item.getLocation()
        );
    }

    public InvoiceItemResponse toInvoiceItemResponse(InvoiceItem item) {
        if (item == null) {
            return null;
        }

        Invoice invoice = item.getInvoice();
        Product product = item.getProduct();
        com.programa.AutoGuest.entity.Service service = item.getService();

        return new InvoiceItemResponse(
            item.getId(),
            invoice != null ? invoice.getId() : null,
            invoice != null ? invoice.getInvoiceNumber() : null,
            product != null ? product.getId() : null,
            product != null ? product.getName() : null,
            service != null ? service.getId() : null,
            service != null ? service.getName() : null,
            item.getDescription(),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getDiscount(),
            item.getTaxAmount(),
            item.getSubtotal()
        );
    }

    public AppointmentResponse toAppointmentResponse(Appointment appointment) {
        if (appointment == null) {
            return null;
        }

        Branch branch = appointment.getBranch();
        Customer customer = appointment.getCustomer();
        Vehicle vehicle = appointment.getVehicle();
        com.programa.AutoGuest.entity.Service service = appointment.getService();
        User assignedUser = appointment.getAssignedUser();

        return new AppointmentResponse(
            appointment.getId(),
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            customer != null ? customer.getId() : null,
            formatCustomer(customer),
            vehicle != null ? vehicle.getId() : null,
            vehicle != null ? vehicle.getPlate() : null,
            formatVehicle(vehicle),
            service != null ? service.getId() : null,
            service != null ? service.getName() : null,
            assignedUser != null ? assignedUser.getId() : null,
            formatUser(assignedUser),
            appointment.getScheduledDate(),
            appointment.getStartTime(),
            appointment.getEndTime(),
            appointment.getStatus(),
            appointment.getReason(),
            appointment.getNotes()
        );
    }

    public BranchResponse toBranchResponse(Branch branch) {
        if (branch == null) {
            return null;
        }

        return new BranchResponse(
            branch.getId(),
            branch.getName(),
            branch.getAddress(),
            branch.getCity(),
            branch.getPhone(),
            branch.getEmail(),
            branch.getActive()
        );
    }

    public CompanyConfigResponse toCompanyConfigResponse(CompanyConfig config) {
        if (config == null) {
            return null;
        }

        return new CompanyConfigResponse(
            config.getId(),
            config.getBusinessName(),
            config.getTradeName(),
            config.getRuc(),
            config.getAddress(),
            config.getPhone(),
            config.getEmail(),
            config.getCurrency(),
            config.getTaxRate(),
            config.getLogoUrl()
        );
    }

    public ProductCategoryResponse toProductCategoryResponse(ProductCategory category) {
        if (category == null) {
            return null;
        }

        return new ProductCategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }

    public ProductResponse toProductResponse(Product product) {
        if (product == null) {
            return null;
        }

        ProductCategory category = product.getCategory();
        Supplier supplier = product.getSupplier();

        return new ProductResponse(
            product.getId(),
            category != null ? category.getId() : null,
            category != null ? category.getName() : null,
            supplier != null ? supplier.getId() : null,
            supplier != null ? supplier.getBusinessName() : null,
            product.getSku(),
            product.getName(),
            product.getDescription(),
            product.getUnitPrice(),
            product.getCostPrice(),
            product.getMinimumStock(),
            product.getActive()
        );
    }

    public RoleResponse toRoleResponse(Role role) {
        if (role == null) {
            return null;
        }

        return new RoleResponse(
            role.getId(),
            role.getName(),
            role.getDescription()
        );
    }

    public ServiceCategoryResponse toServiceCategoryResponse(ServiceCategory category) {
        if (category == null) {
            return null;
        }

        return new ServiceCategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }

    public ServiceResponse toServiceResponse(com.programa.AutoGuest.entity.Service service) {
        if (service == null) {
            return null;
        }

        ServiceCategory category = service.getCategory();

        return new ServiceResponse(
            service.getId(),
            category != null ? category.getId() : null,
            category != null ? category.getName() : null,
            service.getName(),
            service.getDescription(),
            service.getBasePrice(),
            service.getEstimatedMinutes(),
            service.getActive()
        );
    }

    public SupplierResponse toSupplierResponse(Supplier supplier) {
        if (supplier == null) {
            return null;
        }

        return new SupplierResponse(
            supplier.getId(),
            supplier.getBusinessName(),
            supplier.getRuc(),
            supplier.getContactName(),
            supplier.getPhone(),
            supplier.getEmail(),
            supplier.getAddress()
        );
    }

    public VehicleBrandResponse toVehicleBrandResponse(VehicleBrand brand) {
        if (brand == null) {
            return null;
        }

        return new VehicleBrandResponse(
            brand.getId(),
            brand.getName()
        );
    }

    public VehicleModelResponse toVehicleModelResponse(VehicleModel model) {
        if (model == null) {
            return null;
        }

        VehicleBrand brand = model.getBrand();

        return new VehicleModelResponse(
            model.getId(),
            brand != null ? brand.getId() : null,
            brand != null ? brand.getName() : null,
            model.getName(),
            model.getYearFrom(),
            model.getYearTo()
        );
    }

    private String formatCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
        return String.join(" ", nullToBlank(customer.getFirstName()), nullToBlank(customer.getLastName())).trim();
    }

    private String formatUser(User user) {
        if (user == null) {
            return null;
        }
        return String.join(" ", nullToBlank(user.getFirstName()), nullToBlank(user.getLastName())).trim();
    }

    private String formatVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        VehicleModel model = vehicle.getModel();
        VehicleBrand brand = model != null ? model.getBrand() : null;
        return String.join(
            " ",
            brand != null ? nullToBlank(brand.getName()) : "",
            model != null ? nullToBlank(model.getName()) : ""
        ).trim();
    }

    private String nullToBlank(String value) {
        return value != null ? value : "";
    }
}
