package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.WorkOrderProductResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.WorkOrderProductRequest;
import com.programa.AutoGuest.service.WorkOrderProductService;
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
@RequestMapping("/api/work-order-products")
public class WorkOrderProductController {

    private final WorkOrderProductService workOrderProductService;

    public WorkOrderProductController(WorkOrderProductService workOrderProductService) {
        this.workOrderProductService = workOrderProductService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<WorkOrderProductResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(workOrderProductService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderProductResponse> findById(@PathVariable Long id) {
        return workOrderProductService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WorkOrderProductResponse> create(@Valid @RequestBody WorkOrderProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderProductService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkOrderProductResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody WorkOrderProductRequest request
    ) {
        if (!workOrderProductService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(workOrderProductService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!workOrderProductService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        workOrderProductService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
