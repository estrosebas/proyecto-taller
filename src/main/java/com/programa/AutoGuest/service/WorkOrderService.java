package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderResponseMapper;
import com.programa.AutoGuest.dto.WorkOrderDetailResponse;
import com.programa.AutoGuest.dto.request.WorkOrderCreateRequest;
import com.programa.AutoGuest.dto.request.WorkOrderServiceItemRequest;
import com.programa.AutoGuest.dto.request.WorkOrderUpdateRequest;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.Vehicle;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.BranchRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.UserRepository;
import com.programa.AutoGuest.repository.VehicleRepository;
import com.programa.AutoGuest.repository.WorkOrderProductRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkOrderService extends AbstractCrudService<WorkOrder, Long> {

    private static final DateTimeFormatter ORDER_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final WorkOrderRepository repository;
    private final VehicleRepository vehicleRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final WorkOrderServiceItemRepository workOrderServiceItemRepository;
    private final WorkOrderProductRepository workOrderProductRepository;
    private final WorkOrderResponseMapper mapper;

    public WorkOrderService(
        WorkOrderRepository repository,
        VehicleRepository vehicleRepository,
        BranchRepository branchRepository,
        UserRepository userRepository,
        ServiceRepository serviceRepository,
        WorkOrderServiceItemRepository workOrderServiceItemRepository,
        WorkOrderProductRepository workOrderProductRepository,
        WorkOrderResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.vehicleRepository = vehicleRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.workOrderServiceItemRepository = workOrderServiceItemRepository;
        this.workOrderProductRepository = workOrderProductRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public WorkOrder save(WorkOrder entity) {
        Vehicle vehicle = resolveVehicle(entity);
        entity.setVehicle(vehicle);
        entity.setCustomer(vehicle.getCustomer());

        if (entity.getReceptionDate() == null) {
            entity.setReceptionDate(LocalDateTime.now());
        }
        if (entity.getOrderNumber() == null || entity.getOrderNumber().isBlank()) {
            entity.setOrderNumber(generateOrderNumber());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(WorkOrderStatus.PENDING);
        }

        return repository.save(entity);
    }

    @Transactional
    public WorkOrderDetailResponse create(WorkOrderCreateRequest request) {
        WorkOrder workOrder = new WorkOrder();
        applyCreateRequest(workOrder, request);
        WorkOrder savedWorkOrder = repository.save(workOrder);
        List<WorkOrderServiceItem> serviceItems = saveServiceItems(savedWorkOrder, request.services());
        applyServiceTotals(savedWorkOrder, serviceItems, request.estimatedCost());
        WorkOrder savedWithTotals = repository.save(savedWorkOrder);

        return mapper.toDetail(savedWithTotals, serviceItems);
    }

    @Transactional(readOnly = true)
    public List<WorkOrderDetailResponse> findAllDetails() {
        List<WorkOrder> workOrders = repository.findAllByOrderByReceptionDateDesc();
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders);
        return workOrders.stream()
            .map(workOrder -> mapper.toDetail(
                workOrder,
                serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<WorkOrderDetailResponse> findAllDetails(Pageable pageable) {
        Page<WorkOrder> workOrders = repository.findAllByOrderByReceptionDateDesc(pageable);
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders.getContent());
        return workOrders.map(workOrder -> mapper.toDetail(
            workOrder,
            serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
        ));
    }

    @Transactional(readOnly = true)
    public java.util.Optional<WorkOrderDetailResponse> findDetailById(Long id) {
        return repository.findDetailedById(id)
            .map(this::toDetail);
    }

    @Transactional
    public WorkOrder update(Long id, WorkOrderUpdateRequest request) {
        WorkOrder workOrder = getById(id);
        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED || workOrder.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("No se puede editar una orden completada o cancelada.");
        }

        applyUpdateRequest(workOrder, request);
        return repository.save(workOrder);
    }

    @Transactional
    public WorkOrderDetailResponse updateDetail(Long id, WorkOrderUpdateRequest request) {
        return toDetail(update(id, request));
    }

    @Transactional(readOnly = true)
    public List<WorkOrderDetailResponse> findByVehicleId(Long vehicleId) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new EntityNotFoundException("Vehiculo no encontrado.");
        }

        List<WorkOrder> workOrders = repository.findByVehicleIdOrderByReceptionDateDesc(vehicleId);
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders);
        return workOrders.stream()
            .map(workOrder -> mapper.toDetail(
                workOrder,
                serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<WorkOrderDetailResponse> findByVehicleId(Long vehicleId, Pageable pageable) {
        if (!vehicleRepository.existsById(vehicleId)) {
            throw new EntityNotFoundException("Vehiculo no encontrado.");
        }

        Page<WorkOrder> workOrders = repository.findByVehicleIdOrderByReceptionDateDesc(vehicleId, pageable);
        Map<Long, List<WorkOrderServiceItem>> serviceItemsByWorkOrder = findServiceItemsByWorkOrder(workOrders.getContent());
        return workOrders.map(workOrder -> mapper.toDetail(
            workOrder,
            serviceItemsByWorkOrder.getOrDefault(workOrder.getId(), List.of())
        ));
    }

    @Transactional
    public WorkOrder start(Long id) {
        WorkOrder workOrder = getById(id);
        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED || workOrder.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("Solo se pueden iniciar ordenes pendientes.");
        }

        workOrder.setStatus(WorkOrderStatus.IN_PROGRESS);
        return repository.save(workOrder);
    }

    @Transactional
    public WorkOrderDetailResponse startDetail(Long id) {
        return toDetail(start(id));
    }

    @Transactional
    public WorkOrder complete(Long id, BigDecimal finalCost, String observations) {
        WorkOrder workOrder = getById(id);
        if (workOrder.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("No se puede completar una orden cancelada.");
        }
        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED) {
            throw new IllegalStateException("La orden ya esta completada.");
        }
        if (!workOrderServiceItemRepository.existsByWorkOrderId(id)) {
            throw new IllegalStateException("No se puede completar una orden sin servicios registrados.");
        }

        workOrder.setStatus(WorkOrderStatus.COMPLETED);
        workOrder.setCompletedAt(LocalDateTime.now());
        workOrder.setFinalCost(resolveFinalCost(workOrder, finalCost));
        if (observations != null && !observations.isBlank()) {
            workOrder.setNotes(observations.trim());
        }

        return repository.save(workOrder);
    }

    @Transactional
    public WorkOrderDetailResponse completeDetail(Long id, BigDecimal finalCost, String observations) {
        return toDetail(complete(id, finalCost, observations));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (workOrderServiceItemRepository.existsByWorkOrderId(id)) {
            throw new IllegalStateException("No se puede eliminar una orden con servicios registrados.");
        }
        if (workOrderProductRepository.existsByWorkOrderId(id)) {
            throw new IllegalStateException("No se puede eliminar una orden con productos registrados.");
        }

        super.deleteById(id);
    }

    @Transactional
    public WorkOrder cancel(Long id, String reason) {
        WorkOrder workOrder = getById(id);
        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED) {
            throw new IllegalStateException("No se puede cancelar una orden completada.");
        }

        workOrder.setStatus(WorkOrderStatus.CANCELLED);
        if (reason != null && !reason.isBlank()) {
            workOrder.setNotes(reason.trim());
        }

        return repository.save(workOrder);
    }

    @Transactional
    public WorkOrderDetailResponse cancelDetail(Long id, String reason) {
        return toDetail(cancel(id, reason));
    }

    @Transactional
    public WorkOrder recalculateTotals(Long workOrderId) {
        WorkOrder workOrder = getById(workOrderId);
        List<WorkOrderServiceItem> serviceItems = workOrderServiceItemRepository.findByWorkOrderIdOrderById(workOrderId);
        List<WorkOrderProduct> productItems = workOrderProductRepository.findByWorkOrderIdOrderById(workOrderId);

        BigDecimal laborTotal = serviceItems.stream()
            .map(WorkOrderServiceItem::getSubtotal)
            .map(amount -> defaultAmount(amount, BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal productsTotal = productItems.stream()
            .map(WorkOrderProduct::getSubtotal)
            .map(amount -> defaultAmount(amount, BigDecimal.ZERO))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discountTotal = defaultAmount(workOrder.getDiscountTotal(), BigDecimal.ZERO);
        BigDecimal taxTotal = defaultAmount(workOrder.getTaxTotal(), BigDecimal.ZERO);
        BigDecimal grandTotal = laborTotal.add(productsTotal).subtract(discountTotal).add(taxTotal);

        workOrder.setLaborTotal(laborTotal);
        workOrder.setProductsTotal(productsTotal);
        workOrder.setGrandTotal(grandTotal);
        if (workOrder.getStatus() != WorkOrderStatus.COMPLETED && workOrder.getFinalCost() == null) {
            workOrder.setEstimatedCost(grandTotal);
        }

        return repository.save(workOrder);
    }

    private Vehicle resolveVehicle(WorkOrder entity) {
        if (entity.getVehicle() == null || entity.getVehicle().getId() == null) {
            throw new IllegalArgumentException("No se puede crear mantenimiento sin vehiculo.");
        }

        return vehicleRepository.findById(entity.getVehicle().getId())
            .orElseThrow(() -> new IllegalArgumentException("Vehiculo no encontrado para la orden de mantenimiento."));
    }

    private BigDecimal resolveFinalCost(WorkOrder workOrder, BigDecimal finalCost) {
        if (finalCost != null) {
            return finalCost;
        }
        if (workOrder.getGrandTotal() != null) {
            return workOrder.getGrandTotal();
        }
        if (workOrder.getEstimatedCost() != null) {
            return workOrder.getEstimatedCost();
        }
        return BigDecimal.ZERO;
    }

    private void applyCreateRequest(WorkOrder workOrder, WorkOrderCreateRequest request) {
        Vehicle vehicle = resolveVehicle(request.vehicleId());
        workOrder.setVehicle(vehicle);
        workOrder.setCustomer(vehicle.getCustomer());
        workOrder.setBranch(resolveBranch(request.branchId()));
        workOrder.setAssignedUser(resolveUser(request.assignedUserId(), "Responsable de la orden no encontrado."));
        workOrder.setReceptionDate(request.receptionDate() != null ? request.receptionDate() : LocalDateTime.now());
        workOrder.setPromisedDate(request.promisedDate());
        workOrder.setStatus(resolveInitialStatus(request.status()));
        workOrder.setOrderNumber(generateOrderNumber());
        workOrder.setOdometer(request.odometer());
        workOrder.setCustomerComplaint(trimToNull(request.customerComplaint()));
        workOrder.setDiagnosis(trimToNull(request.diagnosis()));
        workOrder.setEstimatedCost(request.estimatedCost());
        workOrder.setNotes(trimToNull(request.notes()));
        validateDates(workOrder);
    }

    private void applyUpdateRequest(WorkOrder workOrder, WorkOrderUpdateRequest request) {
        Vehicle vehicle = resolveVehicle(request.vehicleId());
        workOrder.setVehicle(vehicle);
        workOrder.setCustomer(vehicle.getCustomer());
        workOrder.setBranch(resolveBranch(request.branchId()));
        workOrder.setAssignedUser(resolveUser(request.assignedUserId(), "Responsable de la orden no encontrado."));
        workOrder.setReceptionDate(request.receptionDate() != null ? request.receptionDate() : workOrder.getReceptionDate());
        workOrder.setPromisedDate(request.promisedDate());
        workOrder.setStatus(request.status() != null ? request.status() : workOrder.getStatus());
        workOrder.setOdometer(request.odometer());
        workOrder.setCustomerComplaint(trimToNull(request.customerComplaint()));
        workOrder.setDiagnosis(trimToNull(request.diagnosis()));
        workOrder.setEstimatedCost(request.estimatedCost());
        workOrder.setFinalCost(request.finalCost());
        workOrder.setNotes(trimToNull(request.notes()));
        validateDates(workOrder);
        validateEditableStatus(workOrder.getStatus());
    }

    private List<WorkOrderServiceItem> saveServiceItems(
        WorkOrder workOrder,
        List<WorkOrderServiceItemRequest> requests
    ) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("La orden debe incluir al menos un servicio.");
        }

        List<WorkOrderServiceItem> serviceItems = requests.stream()
            .map(request -> toServiceItem(workOrder, request))
            .toList();
        return workOrderServiceItemRepository.saveAll(serviceItems);
    }

    private WorkOrderServiceItem toServiceItem(WorkOrder workOrder, WorkOrderServiceItemRequest request) {
        com.programa.AutoGuest.entity.Service service = serviceRepository.findById(request.serviceId())
            .orElseThrow(() -> new IllegalArgumentException("Tipo de servicio no encontrado."));

        WorkOrderServiceItem item = new WorkOrderServiceItem();
        item.setWorkOrder(workOrder);
        item.setService(service);
        item.setTechnician(resolveUser(request.technicianId(), "Tecnico no encontrado."));

        BigDecimal quantity = defaultAmount(request.quantity(), BigDecimal.ONE);
        BigDecimal unitPrice = request.unitPrice() != null ? request.unitPrice() : defaultAmount(service.getBasePrice(), BigDecimal.ZERO);
        BigDecimal discount = defaultAmount(request.discount(), BigDecimal.ZERO);
        BigDecimal subtotal = unitPrice.multiply(quantity).subtract(discount);

        if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El descuento del servicio no puede superar el subtotal.");
        }

        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setDiscount(discount);
        item.setSubtotal(subtotal);
        item.setNotes(trimToNull(request.notes()));
        return item;
    }

    private void applyServiceTotals(
        WorkOrder workOrder,
        List<WorkOrderServiceItem> serviceItems,
        BigDecimal requestedEstimatedCost
    ) {
        BigDecimal laborTotal = serviceItems.stream()
            .map(WorkOrderServiceItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal productsTotal = defaultAmount(workOrder.getProductsTotal(), BigDecimal.ZERO);
        BigDecimal discountTotal = defaultAmount(workOrder.getDiscountTotal(), BigDecimal.ZERO);
        BigDecimal taxTotal = defaultAmount(workOrder.getTaxTotal(), BigDecimal.ZERO);
        BigDecimal grandTotal = laborTotal.add(productsTotal).subtract(discountTotal).add(taxTotal);

        workOrder.setLaborTotal(laborTotal);
        workOrder.setGrandTotal(grandTotal);
        workOrder.setEstimatedCost(requestedEstimatedCost != null ? requestedEstimatedCost : grandTotal);
    }

    private Vehicle resolveVehicle(Long vehicleId) {
        if (vehicleId == null) {
            throw new IllegalArgumentException("No se puede crear mantenimiento sin vehiculo.");
        }

        return vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new IllegalArgumentException("Vehiculo no encontrado para la orden de mantenimiento."));
    }

    private Branch resolveBranch(Long branchId) {
        if (branchId == null) {
            return null;
        }

        return branchRepository.findById(branchId)
            .orElseThrow(() -> new IllegalArgumentException("Sucursal no encontrada para la orden."));
    }

    private User resolveUser(Long userId, String message) {
        if (userId == null) {
            return null;
        }

        return userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException(message));
    }

    private WorkOrderStatus resolveInitialStatus(WorkOrderStatus status) {
        if (status == null) {
            return WorkOrderStatus.PENDING;
        }
        validateEditableStatus(status);
        return status;
    }

    private void validateEditableStatus(WorkOrderStatus status) {
        if (status == WorkOrderStatus.COMPLETED || status == WorkOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("La orden solo puede crearse o editarse como pendiente o en proceso.");
        }
    }

    private void validateDates(WorkOrder workOrder) {
        if (workOrder.getPromisedDate() != null
            && workOrder.getReceptionDate() != null
            && workOrder.getPromisedDate().isBefore(workOrder.getReceptionDate())) {
            throw new IllegalArgumentException("La fecha estimada de entrega no puede ser anterior a la fecha de ingreso.");
        }
    }

    private Map<Long, List<WorkOrderServiceItem>> findServiceItemsByWorkOrder(Collection<WorkOrder> workOrders) {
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

    private WorkOrderDetailResponse toDetail(WorkOrder workOrder) {
        return mapper.toDetail(
            workOrder,
            workOrderServiceItemRepository.findByWorkOrderIdOrderById(workOrder.getId())
        );
    }

    private BigDecimal defaultAmount(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    private String generateOrderNumber() {
        String orderNumber;
        do {
            orderNumber = "ORD-" + LocalDateTime.now().format(ORDER_DATE_FORMAT) + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        } while (repository.existsByOrderNumber(orderNumber));
        return orderNumber;
    }
}
