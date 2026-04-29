package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @EntityGraph(attributePaths = {"workOrder", "customer"})
    Page<Invoice> findAllByOrderByIssueDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"workOrder", "customer"})
    Optional<Invoice> findDetailedById(Long id);

    boolean existsByInvoiceNumberIgnoreCase(String invoiceNumber);

    boolean existsByInvoiceNumberIgnoreCaseAndIdNot(String invoiceNumber, Long id);

    long countByStatus(InvoiceStatus status);
}
