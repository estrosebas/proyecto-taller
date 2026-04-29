package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.InvoiceResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.InvoiceRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.InvoiceService;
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
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final AutoGestResponseMapper mapper;

    public InvoiceController(InvoiceService invoiceService, AutoGestResponseMapper mapper) {
        this.invoiceService = invoiceService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<InvoiceResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(invoiceService.findAll(pageable)
            .map(mapper::toInvoiceResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> findById(@PathVariable Long id) {
        return invoiceService.findById(id)
            .map(mapper::toInvoiceResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody InvoiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toInvoiceResponse(invoiceService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvoiceResponse> update(@PathVariable Long id, @Valid @RequestBody InvoiceRequest request) {
        if (!invoiceService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toInvoiceResponse(invoiceService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!invoiceService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        invoiceService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
