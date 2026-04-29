package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.ServiceCategoryResponse;
import com.programa.AutoGuest.dto.request.ServiceCategoryRequest;
import com.programa.AutoGuest.service.ServiceCategoryService;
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
@RequestMapping("/api/service-categories")
public class ServiceCategoryController {

    private final ServiceCategoryService serviceCategoryService;

    public ServiceCategoryController(ServiceCategoryService serviceCategoryService) {
        this.serviceCategoryService = serviceCategoryService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<ServiceCategoryResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(serviceCategoryService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceCategoryResponse> findById(@PathVariable Long id) {
        return serviceCategoryService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ServiceCategoryResponse> create(@Valid @RequestBody ServiceCategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceCategoryService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceCategoryResponse> update(@PathVariable Long id, @Valid @RequestBody ServiceCategoryRequest request) {
        if (!serviceCategoryService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(serviceCategoryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!serviceCategoryService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        serviceCategoryService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
