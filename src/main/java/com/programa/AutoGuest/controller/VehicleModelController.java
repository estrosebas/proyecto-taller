package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.VehicleModelResponse;
import com.programa.AutoGuest.dto.request.VehicleModelRequest;
import com.programa.AutoGuest.service.VehicleModelService;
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
@RequestMapping("/api/vehicle-models")
public class VehicleModelController {

    private final VehicleModelService vehicleModelService;

    public VehicleModelController(VehicleModelService vehicleModelService) {
        this.vehicleModelService = vehicleModelService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<VehicleModelResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(vehicleModelService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleModelResponse> findById(@PathVariable Long id) {
        return vehicleModelService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VehicleModelResponse> create(@Valid @RequestBody VehicleModelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleModelService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleModelResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleModelRequest request) {
        if (!vehicleModelService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(vehicleModelService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!vehicleModelService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehicleModelService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
