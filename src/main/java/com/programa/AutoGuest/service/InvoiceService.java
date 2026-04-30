package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.InvoiceResponse;
import com.programa.AutoGuest.dto.request.InvoiceRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.WorkOrder;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import com.programa.AutoGuest.mapper.BillingResponseMapper;
import com.programa.AutoGuest.repository.InvoiceItemRepository;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.InvoiceRepository;
import com.programa.AutoGuest.repository.PaymentRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService extends AbstractCrudService<Invoice, Long> {

    private static final DateTimeFormatter INVOICE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final InvoiceRepository repository;
    private final CustomerRepository customerRepository;
    private final WorkOrderRepository workOrderRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    private final BillingResponseMapper mapper;

    public InvoiceService(
        InvoiceRepository repository,
        CustomerRepository customerRepository,
        WorkOrderRepository workOrderRepository,
        InvoiceItemRepository invoiceItemRepository,
        PaymentRepository paymentRepository,
        BillingResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.customerRepository = customerRepository;
        this.workOrderRepository = workOrderRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.paymentRepository = paymentRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Invoice> findAll(Pageable pageable) {
        return repository.findAllByOrderByIssueDateDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InvoiceResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByIssueDateDesc(pageable).map(mapper::toInvoiceResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Invoice> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toInvoiceResponse);
    }

    @Transactional
    public InvoiceResponse create(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        applyRequest(invoice, request, false);
        return mapper.toInvoiceResponse(repository.save(invoice));
    }

    @Transactional
    public InvoiceResponse update(Long id, InvoiceRequest request) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == InvoiceStatus.PAID || invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("No se puede editar una factura pagada o cancelada.");
        }

        applyRequest(invoice, request, true);
        return mapper.toInvoiceResponse(repository.save(invoice));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == InvoiceStatus.PAID || paymentRepository.existsByInvoiceId(id)) {
            throw new IllegalStateException("No se puede eliminar una factura con pagos registrados.");
        }
        if (invoiceItemRepository.existsByInvoiceId(id)) {
            throw new IllegalStateException("No se puede eliminar una factura con items registrados.");
        }

        super.deleteById(id);
    }

    @Transactional
    public void refreshPaymentStatus(Long invoiceId) {
        Invoice invoice = getById(invoiceId);
        BigDecimal paid = paymentRepository.sumAmountByInvoiceIdAndStatus(invoiceId, com.programa.AutoGuest.entity.enums.PaymentStatus.COMPLETED);
        if (paid.compareTo(invoice.getTotal()) >= 0 && invoice.getTotal().compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else if (invoice.getStatus() == InvoiceStatus.PAID) {
            invoice.setStatus(InvoiceStatus.ISSUED);
        }
        repository.save(invoice);
    }

    private void applyRequest(Invoice invoice, InvoiceRequest request, boolean updating) {
        invoice.setCustomer(resolveCustomer(request.customerId()));
        invoice.setWorkOrder(resolveWorkOrder(request.workOrderId()));
        invoice.setInvoiceNumber(resolveInvoiceNumber(request.invoiceNumber(), invoice.getId()));
        invoice.setIssueDate(request.issueDate() != null ? request.issueDate() : defaultIssueDate(invoice, updating));
        invoice.setDueDate(request.dueDate());
        invoice.setStatus(resolveStatus(request.status()));
        invoice.setSubtotal(defaultAmount(request.subtotal(), BigDecimal.ZERO));
        invoice.setDiscountTotal(defaultAmount(request.discountTotal(), BigDecimal.ZERO));
        invoice.setTaxTotal(defaultAmount(request.taxTotal(), BigDecimal.ZERO));
        invoice.setTotal(calculateTotal(invoice.getSubtotal(), invoice.getDiscountTotal(), invoice.getTaxTotal()));
        invoice.setNotes(trimToNull(request.notes()));
        validateInvoice(invoice);
    }

    private LocalDateTime defaultIssueDate(Invoice invoice, boolean updating) {
        if (updating && invoice.getIssueDate() != null) {
            return invoice.getIssueDate();
        }
        return LocalDateTime.now();
    }

    private Customer resolveCustomer(Long customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException("El cliente de la factura es obligatorio.");
        }

        return customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado para la factura."));
    }

    private WorkOrder resolveWorkOrder(Long workOrderId) {
        if (workOrderId == null) {
            return null;
        }

        return workOrderRepository.findById(workOrderId)
            .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada para la factura."));
    }

    private String resolveInvoiceNumber(String requestedNumber, Long currentId) {
        String number = trimToNull(requestedNumber);
        if (number == null) {
            number = generateInvoiceNumber();
        } else {
            number = number.toUpperCase(Locale.ROOT);
        }

        boolean exists = currentId == null
            ? repository.existsByInvoiceNumberIgnoreCase(number)
            : repository.existsByInvoiceNumberIgnoreCaseAndIdNot(number, currentId);
        if (exists) {
            throw new IllegalArgumentException("Ya existe una factura registrada con el numero: " + number);
        }

        return number;
    }

    private InvoiceStatus resolveStatus(InvoiceStatus status) {
        if (status == null) {
            return InvoiceStatus.DRAFT;
        }
        if (status == InvoiceStatus.PAID) {
            throw new IllegalArgumentException("Una factura solo puede marcarse como pagada mediante pagos completados.");
        }
        return status;
    }

    private void validateInvoice(Invoice invoice) {
        if (invoice.getDiscountTotal().compareTo(invoice.getSubtotal()) > 0) {
            throw new IllegalArgumentException("El descuento de la factura no puede superar el subtotal.");
        }
        if (invoice.getDueDate() != null && invoice.getIssueDate() != null
            && invoice.getDueDate().isBefore(invoice.getIssueDate().toLocalDate())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede ser anterior a la emision.");
        }
    }

    private BigDecimal calculateTotal(BigDecimal subtotal, BigDecimal discountTotal, BigDecimal taxTotal) {
        return subtotal.subtract(discountTotal).add(taxTotal);
    }

    private BigDecimal defaultAmount(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }

    private String generateInvoiceNumber() {
        return "INV-" + LocalDateTime.now().format(INVOICE_DATE_FORMAT) + "-"
            + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
