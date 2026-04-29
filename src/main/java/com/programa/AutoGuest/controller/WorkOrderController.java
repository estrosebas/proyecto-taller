package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.WorkOrderDetailResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.WorkOrderCreateRequest;
import com.programa.AutoGuest.dto.request.WorkOrderUpdateRequest;
import com.programa.AutoGuest.service.WorkOrderService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<WorkOrderDetailResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(workOrderService.findAllDetails(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderDetailResponse> findById(@PathVariable Long id) {
        return workOrderService.findDetailById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WorkOrderDetailResponse> create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workOrderService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkOrderDetailResponse> update(@PathVariable Long id, @Valid @RequestBody WorkOrderUpdateRequest request) {
        if (!workOrderService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(workOrderService.updateDetail(id, request));
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<WorkOrderDetailResponse> start(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.startDetail(id));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<WorkOrderDetailResponse> complete(
        @PathVariable Long id,
        @RequestParam(required = false) BigDecimal finalCost,
        @RequestParam(required = false) String observations
    ) {
        return ResponseEntity.ok(workOrderService.completeDetail(id, finalCost, observations));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<WorkOrderDetailResponse> cancel(
        @PathVariable Long id,
        @RequestParam(required = false) String reason
    ) {
        return ResponseEntity.ok(workOrderService.cancelDetail(id, reason));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!workOrderService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        workOrderService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
