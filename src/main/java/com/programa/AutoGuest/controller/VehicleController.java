package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.WorkOrderDetailResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.VehicleResponse;
import com.programa.AutoGuest.dto.request.VehicleRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.VehicleService;
import com.programa.AutoGuest.service.WorkOrderService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final WorkOrderService workOrderService;
    private final AutoGestResponseMapper mapper;

    public VehicleController(
        VehicleService vehicleService,
        WorkOrderService workOrderService,
        AutoGestResponseMapper mapper
    ) {
        this.vehicleService = vehicleService;
        this.workOrderService = workOrderService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<VehicleResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(vehicleService.findAll(pageable)
            .map(mapper::toVehicleResponse)));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<VehicleResponse>> search(
        @RequestParam(required = false) String term,
        Pageable pageable
    ) {
        return ResponseEntity.ok(PageResponse.from(vehicleService.search(term, pageable)
            .map(mapper::toVehicleResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponse> findById(@PathVariable Long id) {
        return vehicleService.findById(id)
            .map(mapper::toVehicleResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/work-orders")
    public ResponseEntity<PageResponse<WorkOrderDetailResponse>> findWorkOrders(@PathVariable Long id, Pageable pageable) {
        if (!vehicleService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(PageResponse.from(workOrderService.findByVehicleId(id, pageable)));
    }

    @PostMapping
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toVehicleResponse(vehicleService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        if (!vehicleService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toVehicleResponse(vehicleService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!vehicleService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehicleService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
