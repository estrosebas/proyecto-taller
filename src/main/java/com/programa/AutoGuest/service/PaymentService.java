package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.PaymentResponse;
import com.programa.AutoGuest.dto.request.PaymentRequest;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.Payment;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import com.programa.AutoGuest.entity.enums.PaymentStatus;
import com.programa.AutoGuest.mapper.BillingResponseMapper;
import com.programa.AutoGuest.repository.InvoiceRepository;
import com.programa.AutoGuest.repository.PaymentRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService extends AbstractCrudService<Payment, Long> {

    private final PaymentRepository repository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceService invoiceService;
    private final BillingResponseMapper mapper;

    public PaymentService(
        PaymentRepository repository,
        InvoiceRepository invoiceRepository,
        InvoiceService invoiceService,
        BillingResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceService = invoiceService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> findAll(Pageable pageable) {
        return repository.findAllByOrderByPaymentDateDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByPaymentDateDesc(pageable).map(mapper::toPaymentResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Payment> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toPaymentResponse);
    }

    @Transactional
    public PaymentResponse create(PaymentRequest request) {
        Payment payment = new Payment();
        applyRequest(payment, request);
        Payment saved = repository.save(payment);
        invoiceService.refreshPaymentStatus(saved.getInvoice().getId());
        return mapper.toPaymentResponse(saved);
    }

    @Transactional
    public PaymentResponse update(Long id, PaymentRequest request) {
        Payment payment = getById(id);
        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("No se puede editar un pago completado; registre una anulacion si corresponde.");
        }

        Long previousInvoiceId = payment.getInvoice().getId();
        applyRequest(payment, request);
        Payment saved = repository.save(payment);
        invoiceService.refreshPaymentStatus(saved.getInvoice().getId());
        if (!previousInvoiceId.equals(saved.getInvoice().getId())) {
            invoiceService.refreshPaymentStatus(previousInvoiceId);
        }
        return mapper.toPaymentResponse(saved);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Payment payment = getById(id);
        if (payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("No se puede eliminar un pago completado.");
        }

        Long invoiceId = payment.getInvoice().getId();
        super.deleteById(id);
        invoiceService.refreshPaymentStatus(invoiceId);
    }

    private void applyRequest(Payment payment, PaymentRequest request) {
        payment.setInvoice(resolveInvoice(request.invoiceId()));
        payment.setPaymentDate(request.paymentDate() != null ? request.paymentDate() : LocalDateTime.now());
        payment.setMethod(request.method());
        payment.setStatus(request.status() != null ? request.status() : PaymentStatus.PENDING);
        payment.setAmount(request.amount());
        payment.setReferenceNumber(trimToNull(request.referenceNumber()));
        payment.setNotes(trimToNull(request.notes()));
        validatePayment(payment);
    }

    private Invoice resolveInvoice(Long invoiceId) {
        if (invoiceId == null) {
            throw new IllegalArgumentException("La factura del pago es obligatoria.");
        }

        return invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada para el pago."));
    }

    private void validatePayment(Payment payment) {
        Invoice invoice = payment.getInvoice();
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("No se pueden registrar pagos en una factura cancelada.");
        }
        if (invoice.getStatus() == InvoiceStatus.DRAFT && payment.getStatus() == PaymentStatus.COMPLETED) {
            throw new IllegalStateException("No se puede completar un pago de una factura en borrador.");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
