package com.programa.AutoGuest.repository;

import com.programa.AutoGuest.entity.Payment;
import com.programa.AutoGuest.entity.enums.PaymentStatus;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"invoice"})
    Page<Payment> findAllByOrderByPaymentDateDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"invoice"})
    Optional<Payment> findDetailedById(Long id);

    boolean existsByInvoiceId(Long invoiceId);

    @Query("""
        select coalesce(sum(p.amount), 0)
        from Payment p
        where p.invoice.id = :invoiceId
          and p.status = :status
        """)
    BigDecimal sumAmountByInvoiceIdAndStatus(
        @Param("invoiceId") Long invoiceId,
        @Param("status") PaymentStatus status
    );
}
