package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.PaymentResponse;
import com.programa.AutoGuest.dto.request.PaymentRequest;
import com.programa.AutoGuest.service.AutoGestResponseMapper;
import com.programa.AutoGuest.service.PaymentService;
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
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AutoGestResponseMapper mapper;

    public PaymentController(PaymentService paymentService, AutoGestResponseMapper mapper) {
        this.paymentService = paymentService;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<PageResponse<PaymentResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(paymentService.findAll(pageable)
            .map(mapper::toPaymentResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> findById(@PathVariable Long id) {
        return paymentService.findById(id)
            .map(mapper::toPaymentResponse)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toPaymentResponse(paymentService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentResponse> update(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        if (!paymentService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(mapper.toPaymentResponse(paymentService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!paymentService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        paymentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
