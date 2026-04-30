package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.WorkOrderItemResponseMapper;
import com.programa.AutoGuest.dto.WorkOrderProductResponse;
import com.programa.AutoGuest.dto.request.WorkOrderProductRequest;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.WorkOrderProduct;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.WarehouseRepository;
import com.programa.AutoGuest.repository.WorkOrderProductRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkOrderProductService extends AbstractCrudService<WorkOrderProduct, Long> {

    private final WorkOrderProductRepository repository;
    private final WorkOrderRepository workOrderRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final WorkOrderService workOrderService;
    private final WorkOrderItemResponseMapper mapper;

    public WorkOrderProductService(
        WorkOrderProductRepository repository,
        WorkOrderRepository workOrderRepository,
        ProductRepository productRepository,
        WarehouseRepository warehouseRepository,
        WorkOrderService workOrderService,
        WorkOrderItemResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.workOrderRepository = workOrderRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.workOrderService = workOrderService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<WorkOrderProductResponse> findAllResponses() {
        return repository.findAllByOrderByIdAsc().stream()
            .map(mapper::toWorkOrderProductResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<WorkOrderProductResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable)
            .map(mapper::toWorkOrderProductResponse);
    }

    @Transactional(readOnly = true)
    public Optional<WorkOrderProductResponse> findResponseById(Long id) {
        return repository.findDetailedById(id)
            .map(mapper::toWorkOrderProductResponse);
    }

    @Transactional
    public WorkOrderProductResponse create(WorkOrderProductRequest request) {
        WorkOrderProduct item = toEntity(new WorkOrderProduct(), request);
        return mapper.toWorkOrderProductResponse(saveAndRecalculate(item, null));
    }

    @Transactional
    public WorkOrderProductResponse update(Long id, WorkOrderProductRequest request) {
        WorkOrderProduct item = getById(id);
        Long previousWorkOrderId = item.getWorkOrder() != null ? item.getWorkOrder().getId() : null;
        validateEditableWorkOrder(previousWorkOrderId);
        item = toEntity(item, request);
        return mapper.toWorkOrderProductResponse(saveAndRecalculate(item, previousWorkOrderId));
    }

    @Override
    @Transactional
    public WorkOrderProduct save(WorkOrderProduct entity) {
        return saveAndRecalculate(normalize(entity), null);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        WorkOrderProduct item = repository.findDetailedById(id)
            .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Entity not found with id: " + id));
        Long workOrderId = item.getWorkOrder().getId();
        validateEditableWorkOrder(workOrderId);

        repository.delete(item);
        repository.flush();
        workOrderService.recalculateTotals(workOrderId);
    }

    private WorkOrderProduct toEntity(WorkOrderProduct item, WorkOrderProductRequest request) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(request.workOrderId());
        Product product = new Product();
        product.setId(request.productId());
        Warehouse warehouse = null;
        if (request.warehouseId() != null) {
            warehouse = new Warehouse();
            warehouse.setId(request.warehouseId());
        }

        item.setWorkOrder(workOrder);
        item.setProduct(product);
        item.setWarehouse(warehouse);
        item.setQuantity(request.quantity());
        item.setUnitPrice(request.unitPrice());
        item.setDiscount(request.discount());
        return normalize(item);
    }

    private WorkOrderProduct normalize(WorkOrderProduct item) {
        WorkOrder workOrder = resolveWorkOrder(item);
        Product product = resolveProduct(item);
        Warehouse warehouse = resolveWarehouse(item);

        BigDecimal quantity = defaultAmount(item.getQuantity(), BigDecimal.ONE);
        BigDecimal unitPrice = item.getUnitPrice() != null
            ? item.getUnitPrice()
            : defaultAmount(product.getUnitPrice(), BigDecimal.ZERO);
        BigDecimal discount = defaultAmount(item.getDiscount(), BigDecimal.ZERO);
        BigDecimal subtotal = unitPrice.multiply(quantity).subtract(discount);
        if (subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El descuento del producto no puede superar el subtotal.");
        }

        item.setWorkOrder(workOrder);
        item.setProduct(product);
        item.setWarehouse(warehouse);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setDiscount(discount);
        item.setSubtotal(subtotal);
        return item;
    }

    private WorkOrderProduct saveAndRecalculate(WorkOrderProduct item, Long previousWorkOrderId) {
        WorkOrderProduct saved = repository.save(item);
        Long currentWorkOrderId = saved.getWorkOrder().getId();
        workOrderService.recalculateTotals(currentWorkOrderId);
        if (previousWorkOrderId != null && !previousWorkOrderId.equals(currentWorkOrderId)) {
            workOrderService.recalculateTotals(previousWorkOrderId);
        }
        return repository.findDetailedById(saved.getId()).orElse(saved);
    }

    private WorkOrder resolveWorkOrder(WorkOrderProduct item) {
        if (item.getWorkOrder() == null || item.getWorkOrder().getId() == null) {
            throw new IllegalArgumentException("La orden de trabajo es obligatoria para el producto.");
        }

        WorkOrder workOrder = workOrderRepository.findById(item.getWorkOrder().getId())
            .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada."));
        validateEditableWorkOrder(workOrder);
        return workOrder;
    }

    private Product resolveProduct(WorkOrderProduct item) {
        if (item.getProduct() == null || item.getProduct().getId() == null) {
            throw new IllegalArgumentException("El producto es obligatorio.");
        }

        return productRepository.findById(item.getProduct().getId())
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
    }

    private Warehouse resolveWarehouse(WorkOrderProduct item) {
        if (item.getWarehouse() == null || item.getWarehouse().getId() == null) {
            return null;
        }

        return warehouseRepository.findById(item.getWarehouse().getId())
            .orElseThrow(() -> new IllegalArgumentException("Almacen no encontrado."));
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
            throw new IllegalStateException("No se pueden modificar productos de una orden completada o cancelada.");
        }
    }

    private BigDecimal defaultAmount(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }
}
