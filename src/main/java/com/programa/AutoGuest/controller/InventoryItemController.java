package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.InventoryItemResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.InventoryItemRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.InventoryItemService;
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
@RequestMapping("/api/inventory-items")
public class InventoryItemController {

    private final InventoryItemService inventoryItemService;
    private final AutoGestResponseMapper mapper;

    public InventoryItemController(InventoryItemService inventoryItemService, AutoGestResponseMapper mapper) {
        this.inventoryItemService = inventoryItemService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<InventoryItemResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(inventoryItemService.findAll(pageable)
            .map(mapper::toInventoryItemResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> findById(@PathVariable Long id) {
        return inventoryItemService.findById(id)
            .map(mapper::toInventoryItemResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InventoryItemResponse> create(@Valid @RequestBody InventoryItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toInventoryItemResponse(inventoryItemService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> update(@PathVariable Long id, @Valid @RequestBody InventoryItemRequest request) {
        if (!inventoryItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toInventoryItemResponse(inventoryItemService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!inventoryItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        inventoryItemService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
