package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.request.CustomerRequest;
import com.programa.AutoGuest.dto.CustomerResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.VehicleResponse;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.CustomerService;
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
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final AutoGestResponseMapper mapper;

    public CustomerController(CustomerService customerService, AutoGestResponseMapper mapper) {
        this.customerService = customerService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CustomerResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(customerService.findAll(pageable)
            .map(mapper::toCustomerResponse)));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<CustomerResponse>> search(
        @RequestParam(required = false) String term,
        Pageable pageable
    ) {
        return ResponseEntity.ok(PageResponse.from(customerService.search(term, pageable)
            .map(mapper::toCustomerResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> findById(@PathVariable Long id) {
        return customerService.findById(id)
            .map(mapper::toCustomerResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/vehicles")
    public ResponseEntity<PageResponse<VehicleResponse>> findVehicles(@PathVariable Long id, Pageable pageable) {
        if (!customerService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(PageResponse.from(customerService.findVehicles(id, pageable)
            .map(mapper::toVehicleResponse)));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toCustomerResponse(customerService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        if (!customerService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toCustomerResponse(customerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!customerService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        customerService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
