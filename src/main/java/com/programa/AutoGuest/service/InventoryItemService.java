package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.InventoryItemResponse;
import com.programa.AutoGuest.dto.request.InventoryItemRequest;
import com.programa.AutoGuest.entity.InventoryItem;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.Warehouse;
import com.programa.AutoGuest.mapper.InventoryResponseMapper;
import com.programa.AutoGuest.repository.InventoryItemRepository;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.WarehouseRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryItemService extends AbstractCrudService<InventoryItem, Long> {

    private final InventoryItemRepository repository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryResponseMapper mapper;

    public InventoryItemService(
        InventoryItemRepository repository,
        ProductRepository productRepository,
        WarehouseRepository warehouseRepository,
        InventoryResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryItem> findAll(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InventoryItemResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable).map(mapper::toInventoryItemResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InventoryItem> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<InventoryItemResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toInventoryItemResponse);
    }

    @Transactional
    public InventoryItemResponse create(InventoryItemRequest request) {
        if (repository.existsByProductIdAndWarehouseId(request.productId(), request.warehouseId())) {
            throw new IllegalArgumentException("Ya existe inventario para ese producto y almacen.");
        }

        return mapper.toInventoryItemResponse(repository.save(toEntity(new InventoryItem(), request)));
    }

    @Transactional
    public InventoryItemResponse update(Long id, InventoryItemRequest request) {
        InventoryItem item = getById(id);
        if (repository.existsByProductIdAndWarehouseIdAndIdNot(request.productId(), request.warehouseId(), id)) {
            throw new IllegalArgumentException("Ya existe inventario para ese producto y almacen.");
        }

        return mapper.toInventoryItemResponse(repository.save(toEntity(item, request)));
    }

    private InventoryItem toEntity(InventoryItem item, InventoryItemRequest request) {
        item.setProduct(resolveProduct(request.productId()));
        item.setWarehouse(resolveWarehouse(request.warehouseId()));
        item.setQuantity(defaultAmount(request.quantity(), BigDecimal.ZERO));
        item.setReservedQuantity(defaultAmount(request.reservedQuantity(), BigDecimal.ZERO));
        item.setLocation(trimToNull(request.location()));
        validateStock(item);
        return item;
    }

    private Product resolveProduct(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("El producto del inventario es obligatorio.");
        }

        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado para inventario."));
        if (Boolean.FALSE.equals(product.getActive())) {
            throw new IllegalStateException("No se puede administrar stock de un producto inactivo.");
        }
        return product;
    }

    private Warehouse resolveWarehouse(Long warehouseId) {
        if (warehouseId == null) {
            throw new IllegalArgumentException("El almacen del inventario es obligatorio.");
        }

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
            .orElseThrow(() -> new IllegalArgumentException("Almacen no encontrado para inventario."));
        if (Boolean.FALSE.equals(warehouse.getActive())) {
            throw new IllegalStateException("No se puede administrar stock de un almacen inactivo.");
        }
        return warehouse;
    }

    private void validateStock(InventoryItem item) {
        if (item.getReservedQuantity().compareTo(item.getQuantity()) > 0) {
            throw new IllegalArgumentException("La cantidad reservada no puede superar la cantidad total.");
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
