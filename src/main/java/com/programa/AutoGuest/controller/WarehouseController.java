package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.WarehouseResponse;
import com.programa.AutoGuest.dto.request.WarehouseRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.WarehouseService;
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
@RequestMapping("/api/warehouses")
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final AutoGestResponseMapper mapper;

    public WarehouseController(WarehouseService warehouseService, AutoGestResponseMapper mapper) {
        this.warehouseService = warehouseService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<WarehouseResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(warehouseService.findAll(pageable)
            .map(mapper::toWarehouseResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseResponse> findById(@PathVariable Long id) {
        return warehouseService.findById(id)
            .map(mapper::toWarehouseResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<WarehouseResponse> create(@Valid @RequestBody WarehouseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toWarehouseResponse(warehouseService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WarehouseResponse> update(@PathVariable Long id, @Valid @RequestBody WarehouseRequest request) {
        if (!warehouseService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toWarehouseResponse(warehouseService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!warehouseService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        warehouseService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
