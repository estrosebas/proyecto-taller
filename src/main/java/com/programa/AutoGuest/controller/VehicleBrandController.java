package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.VehicleBrandResponse;
import com.programa.AutoGuest.dto.request.VehicleBrandRequest;
import com.programa.AutoGuest.service.VehicleBrandService;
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
@RequestMapping("/api/vehicle-brands")
public class VehicleBrandController {

    private final VehicleBrandService vehicleBrandService;

    public VehicleBrandController(VehicleBrandService vehicleBrandService) {
        this.vehicleBrandService = vehicleBrandService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<VehicleBrandResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(vehicleBrandService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleBrandResponse> findById(@PathVariable Long id) {
        return vehicleBrandService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VehicleBrandResponse> create(@Valid @RequestBody VehicleBrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleBrandService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleBrandResponse> update(@PathVariable Long id, @Valid @RequestBody VehicleBrandRequest request) {
        if (!vehicleBrandService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(vehicleBrandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!vehicleBrandService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        vehicleBrandService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
