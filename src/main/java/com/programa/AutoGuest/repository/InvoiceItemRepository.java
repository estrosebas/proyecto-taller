package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.InvoiceItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {

    @EntityGraph(attributePaths = {"invoice", "product", "service"})
    Page<InvoiceItem> findAllByOrderByIdAsc(Pageable pageable);

    @EntityGraph(attributePaths = {"invoice", "product", "service"})
    Optional<InvoiceItem> findDetailedById(Long id);

    boolean existsByInvoiceId(Long invoiceId);

    @EntityGraph(attributePaths = {"invoice", "product", "service"})
    List<InvoiceItem> findByInvoiceIdOrderById(Long invoiceId);
}
