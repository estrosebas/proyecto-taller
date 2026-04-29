package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.InvoiceItemResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.InvoiceItemRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.InvoiceItemService;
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
@RequestMapping("/api/invoice-items")
public class InvoiceItemController {

    private final InvoiceItemService invoiceItemService;
    private final AutoGestResponseMapper mapper;

    public InvoiceItemController(InvoiceItemService invoiceItemService, AutoGestResponseMapper mapper) {
        this.invoiceItemService = invoiceItemService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<InvoiceItemResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(invoiceItemService.findAll(pageable)
            .map(mapper::toInvoiceItemResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceItemResponse> findById(@PathVariable Long id) {
        return invoiceItemService.findById(id)
            .map(mapper::toInvoiceItemResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InvoiceItemResponse> create(@Valid @RequestBody InvoiceItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toInvoiceItemResponse(invoiceItemService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvoiceItemResponse> update(@PathVariable Long id, @Valid @RequestBody InvoiceItemRequest request) {
        if (!invoiceItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toInvoiceItemResponse(invoiceItemService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!invoiceItemService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        invoiceItemService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
