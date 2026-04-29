package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.BranchResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.dto.request.BranchRequest;
import com.programa.AutoGuest.service.BranchService;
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
@RequestMapping("/api/branches")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<BranchResponse>> findAll(Pageable pageable) {
        return ResponseEntity.ok(PageResponse.from(branchService.findAllResponses(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchResponse> findById(@PathVariable Long id) {
        return branchService.findResponseById(id)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BranchResponse> create(@Valid @RequestBody BranchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(branchService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BranchResponse> update(@PathVariable Long id, @Valid @RequestBody BranchRequest request) {
        if (!branchService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(branchService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!branchService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        branchService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
