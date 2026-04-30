package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderItemResponseMapper;
import com.programa.AutoGuest.dto.WorkOrderServiceItemResponse;
import com.programa.AutoGuest.dto.request.WorkOrderServiceItemUpsertRequest;
import com.programa.AutoGuest.entity.User;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderServiceItem;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.ServiceRepository;
import com.programa.AutoGuest.repository.UserRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import com.programa.AutoGuest.repository.WorkOrderServiceItemRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkOrderServiceItemService extends AbstractCrudService<WorkOrderServiceItem, Long> {

    private final WorkOrderServiceItemRepository repository;
    private final WorkOrderRepository workOrderRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final WorkOrderService workOrderService;
    private final WorkOrderItemResponseMapper mapper;

    public WorkOrderServiceItemService(
        WorkOrderServiceItemRepository repository,
        WorkOrderRepository workOrderRepository,
        ServiceRepository serviceRepository,
        UserRepository userRepository,
        WorkOrderService workOrderService,
        WorkOrderItemResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.workOrderRepository = workOrderRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.workOrderService = workOrderService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<WorkOrderServiceItemResponse> findAllResponses() {
        return repository.findAllByOrderByIdAsc().stream()
            .map(mapper::toWorkOrderServiceItemResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<WorkOrderServiceItemResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable)
            .map(mapper::toWorkOrderServiceItemResponse);
    }

    @Transactional(readOnly = true)
    public Optional<WorkOrderServiceItemResponse> findResponseById(Long id) {
        return repository.findDetailedById(id)
            .map(mapper::toWorkOrderServiceItemResponse);
    }

    @Transactional
    public WorkOrderServiceItemResponse create(WorkOrderServiceItemUpsertRequest request) {
        WorkOrderServiceItem item = toEntity(new WorkOrderServiceItem(), request);
        return mapper.toWorkOrderServiceItemResponse(saveAndRecalculate(item, null));
    }

    @Transactional
    public WorkOrderServiceItemResponse update(Long id, WorkOrderServiceItemUpsertRequest request) {
        WorkOrderServiceItem item = getById(id);
        Long previousWorkOrderId = item.getWorkOrder() != null ? item.getWorkOrder().getId() : null;
        validateEditableWorkOrder(previousWorkOrderId);
        item = toEntity(item, request);
        return mapper.toWorkOrderServiceItemResponse(saveAndRecalculate(item, previousWorkOrderId));
    }

    @Override
    @Transactional
    public WorkOrderServiceItem save(WorkOrderServiceItem entity) {
        return saveAndRecalculate(normalize(entity), null);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        WorkOrderServiceItem item = repository.findDetailedById(id)
            .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Entity not found with id: " + id));
        Long workOrderId = item.getWorkOrder().getId();
        validateEditableWorkOrder(workOrderId);

        repository.delete(item);
        repository.flush();
        workOrderService.recalculateTotals(workOrderId);
    }

    private WorkOrderServiceItem toEntity(
        WorkOrderServiceItem item,
        WorkOrderServiceItemUpsertRequest request
    ) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(request.workOrderId());
        com.programa.AutoGuest.entity.Service service = new com.programa.AutoGuest.entity.Service();
        service.setId(request.serviceId());
        User technician = null;
        if (request.technicianId() != null) {
            technician = new User();
            technician.setId(request.technicianId());
        }

        item.setWorkOrder(workOrder);
        item.setService(service);
        item.setTechnician(technician);
        item.setQuantity(request.quantity());
        item.setUnitPrice(request.unitPrice());
        item.setDiscount(request.discount());
        item.setNotes(trimToNull(request.notes()));
        return normalize(item);
    }

    private WorkOrderServiceItem normalize(WorkOrderServiceItem item) {
        WorkOrder workOrder = resolveWorkOrder(item);
        com.programa.AutoGuest.entity.Service service = resolveService(item);
        User technician = resolveTechnician(item);

        BigDecimal quantity = defaultAmount(item.getQuantity(), BigDecimal.ONE);
        BigDecimal unitPrice = item.getUnitPrice() != null
            ? item.getUnitPrice()
            : defaultAmount(service.getBasePrice(), BigDecimal.ZERO);
        BigDecimal discount = defaultAmount(item.getDiscount(), BigDecimal.ZERO);
        BigDecimal subtotal = unitPrice.multiply(quantity).subtract(discount);
        if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El descuento del servicio no puede superar el subtotal.");
        }

        item.setWorkOrder(workOrder);
        item.setService(service);
        item.setTechnician(technician);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setDiscount(discount);
        item.setSubtotal(subtotal);
        return item;
    }

    private WorkOrderServiceItem saveAndRecalculate(WorkOrderServiceItem item, Long previousWorkOrderId) {
        WorkOrderServiceItem saved = repository.save(item);
        Long currentWorkOrderId = saved.getWorkOrder().getId();
        workOrderService.recalculateTotals(currentWorkOrderId);
        if (previousWorkOrderId != null && !previousWorkOrderId.equals(currentWorkOrderId)) {
            workOrderService.recalculateTotals(previousWorkOrderId);
        }
        return repository.findDetailedById(saved.getId()).orElse(saved);
    }

    private WorkOrder resolveWorkOrder(WorkOrderServiceItem item) {
        if (item.getWorkOrder() == null || item.getWorkOrder().getId() == null) {
            throw new IllegalArgumentException("La orden de trabajo es obligatoria para el servicio.");
        }

        WorkOrder workOrder = workOrderRepository.findById(item.getWorkOrder().getId())
            .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada."));
        validateEditableWorkOrder(workOrder);
        return workOrder;
    }

    private com.programa.AutoGuest.entity.Service resolveService(WorkOrderServiceItem item) {
        if (item.getService() == null || item.getService().getId() == null) {
            throw new IllegalArgumentException("El tipo de servicio es obligatorio.");
        }

        return serviceRepository.findById(item.getService().getId())
            .orElseThrow(() -> new IllegalArgumentException("Tipo de servicio no encontrado."));
    }

    private User resolveTechnician(WorkOrderServiceItem item) {
        if (item.getTechnician() == null || item.getTechnician().getId() == null) {
            return null;
        }

        return userRepository.findById(item.getTechnician().getId())
            .orElseThrow(() -> new IllegalArgumentException("Tecnico no encontrado."));
    }

    private void validateEditableWorkOrder(Long workOrderId) {
        if (workOrderId == null) {
            return;
        }

        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
            .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada."));
        validateEditableWorkOrder(workOrder);
    }

    private void validateEditableWorkOrder(WorkOrder workOrder) {
        if (workOrder.getStatus() == WorkOrderStatus.COMPLETED || workOrder.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new IllegalStateException("No se pueden modificar servicios de una orden completada o cancelada.");
        }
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
}
