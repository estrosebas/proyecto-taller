package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.CatalogResponseMapper;
import com.programa.AutoGuest.dto.ProductCategoryResponse;
import com.programa.AutoGuest.dto.request.ProductCategoryRequest;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.repository.ProductCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductCategoryService extends AbstractCrudService<ProductCategory, Long> {

    private final ProductCategoryRepository repository;
    private final CatalogResponseMapper mapper;

    public ProductCategoryService(ProductCategoryRepository repository, CatalogResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<ProductCategoryResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toProductCategoryResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<ProductCategoryResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toProductCategoryResponse);
    }

    @Transactional
    public ProductCategoryResponse create(ProductCategoryRequest request) {
        ProductCategory category = new ProductCategory();
        applyRequest(category, request);
        return mapper.toProductCategoryResponse(repository.save(category));
    }

    @Transactional
    public ProductCategoryResponse update(Long id, ProductCategoryRequest request) {
        ProductCategory category = getById(id);
        applyRequest(category, request);
        return mapper.toProductCategoryResponse(repository.save(category));
    }

    private void applyRequest(ProductCategory category, ProductCategoryRequest request) {
        category.setName(trimToNull(request.name()));
        category.setDescription(trimToNull(request.description()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
