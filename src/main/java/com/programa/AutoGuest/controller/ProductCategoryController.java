package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.ProductCategoryResponse;
import com.programa.AutoGuest.dto.request.ProductCategoryRequest;
import com.programa.AutoGuest.service.ProductCategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product-categories")
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    public ProductCategoryController(ProductCategoryService productCategoryService) {
        this.productCategoryService = productCategoryService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProductCategoryResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(productCategoryService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductCategoryResponse> findById(@PathVariable Long id) {
        return productCategoryService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProductCategoryResponse> create(@Valid @RequestBody ProductCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productCategoryService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductCategoryResponse> update(@PathVariable Long id, @Valid @RequestBody ProductCategoryRequest request) {
        if (!productCategoryService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productCategoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!productCategoryService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productCategoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
