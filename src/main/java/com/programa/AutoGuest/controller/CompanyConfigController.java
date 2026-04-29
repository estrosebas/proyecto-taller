package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.CompanyConfigResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.CompanyConfigRequest;
import com.programa.AutoGuest.service.CompanyConfigService;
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
@RequestMapping("/api/company-configs")
public class CompanyConfigController {

    private final CompanyConfigService companyConfigService;

    public CompanyConfigController(CompanyConfigService companyConfigService) {
        this.companyConfigService = companyConfigService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CompanyConfigResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(companyConfigService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyConfigResponse> findById(@PathVariable Long id) {
        return companyConfigService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CompanyConfigResponse> create(@Valid @RequestBody CompanyConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyConfigService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyConfigResponse> update(@PathVariable Long id, @Valid @RequestBody CompanyConfigRequest request) {
        if (!companyConfigService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(companyConfigService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!companyConfigService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        companyConfigService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
