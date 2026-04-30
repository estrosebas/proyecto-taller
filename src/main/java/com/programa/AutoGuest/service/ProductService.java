package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.CatalogResponseMapper;
import com.programa.AutoGuest.dto.ProductResponse;
import com.programa.AutoGuest.dto.request.ProductRequest;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.entity.Supplier;
import com.programa.AutoGuest.repository.ProductCategoryRepository;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.SupplierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService extends AbstractCrudService<Product, Long> {

    private final ProductRepository repository;
    private final ProductCategoryRepository productCategoryRepository;
    private final SupplierRepository supplierRepository;
    private final CatalogResponseMapper mapper;

    public ProductService(
        ProductRepository repository,
        ProductCategoryRepository productCategoryRepository,
        SupplierRepository supplierRepository,
        CatalogResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.productCategoryRepository = productCategoryRepository;
        this.supplierRepository = supplierRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toProductResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<ProductResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toProductResponse);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request);
        return mapper.toProductResponse(repository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getById(id);
        applyRequest(product, request);
        return mapper.toProductResponse(repository.save(product));
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setCategory(resolveCategory(request.categoryId()));
        product.setSupplier(resolveSupplier(request.supplierId()));
        product.setSku(trimToNull(request.sku()));
        product.setName(trimToNull(request.name()));
        product.setDescription(trimToNull(request.description()));
        product.setUnitPrice(request.unitPrice());
        product.setCostPrice(request.costPrice());
        product.setMinimumStock(request.minimumStock());
        product.setActive(request.active() != null ? request.active() : true);
    }

    private ProductCategory resolveCategory(Long categoryId) {
        return productCategoryRepository.findById(categoryId)
            .orElseThrow(() -> new IllegalArgumentException("Categoria de producto no encontrada."));
    }

    private Supplier resolveSupplier(Long supplierId) {
        if (supplierId == null) {
            return null;
        }

        return supplierRepository.findById(supplierId)
            .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado."));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
