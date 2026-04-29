package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.dto.PageResponse;
import com.programa.AutoGuest.entity.enums.WorkOrderStatus;
import com.programa.AutoGuest.service.HistoryService;
import java.time.LocalDate;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<HistoryItemResponse>> search(
        @RequestParam(required = false) Long customerId,
        @RequestParam(required = false) String plate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(required = false) Long serviceId,
        @RequestParam(required = false) WorkOrderStatus status,
        Pageable pageable
    ) {
        return ResponseEntity.ok(PageResponse.from(historyService.search(customerId, plate, from, to, serviceId, status, pageable)));
    }
}
