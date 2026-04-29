package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.WorkOrderServiceItemResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.WorkOrderServiceItemUpsertRequest;
import com.programa.AutoGuest.service.WorkOrderServiceItemService;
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
@RequestMapping("/api/work-order-service-items")
public class WorkOrderServiceItemController {

    private final WorkOrderServiceItemService workOrderServiceItemService;

    public WorkOrderServiceItemController(WorkOrderServiceItemService workOrderServiceItemService) {
        this.workOrderServiceItemService = workOrderServiceItemService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<WorkOrderServiceItemResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(workOrderServiceItemService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderServiceItemResponse> findById(@PathVariable Long id) {
        return workOrderServiceItemService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WorkOrderServiceItemResponse> create(
        @Valid @RequestBody WorkOrderServiceItemUpsertRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderServiceItemService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkOrderServiceItemResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody WorkOrderServiceItemUpsertRequest request
    ) {
        if (!workOrderServiceItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(workOrderServiceItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!workOrderServiceItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        workOrderServiceItemService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
