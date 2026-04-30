package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.InvoiceItemResponse;
import com.programa.AutoGuest.dto.request.InvoiceItemRequest;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.InvoiceItem;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import com.programa.AutoGuest.mapper.BillingResponseMapper;
import com.programa.AutoGuest.repository.InvoiceItemRepository;
import com.programa.AutoGuest.repository.InvoiceRepository;
import com.programa.AutoGuest.repository.ProductRepository;
import com.programa.AutoGuest.repository.ServiceRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceItemService extends AbstractCrudService<InvoiceItem, Long> {

    private final InvoiceItemRepository repository;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final ServiceRepository serviceRepository;
    private final BillingResponseMapper mapper;

    public InvoiceItemService(
        InvoiceItemRepository repository,
        InvoiceRepository invoiceRepository,
        ProductRepository productRepository,
        ServiceRepository serviceRepository,
        BillingResponseMapper mapper
    ) {
        super(repository);
        this.repository = repository;
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
        this.serviceRepository = serviceRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceItem> findAll(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<InvoiceItemResponse> findAllResponses(Pageable pageable) {
        return repository.findAllByOrderByIdAsc(pageable).map(mapper::toInvoiceItemResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InvoiceItem> findById(Long id) {
        return repository.findDetailedById(id);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceItemResponse> findResponseById(Long id) {
        return repository.findDetailedById(id).map(mapper::toInvoiceItemResponse);
    }

    @Transactional
    public InvoiceItemResponse create(InvoiceItemRequest request) {
        InvoiceItem item = toEntity(new InvoiceItem(), request);
        InvoiceItem saved = repository.save(item);
        recalculateInvoiceTotals(saved.getInvoice().getId());
        return mapper.toInvoiceItemResponse(repository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Transactional
    public InvoiceItemResponse update(Long id, InvoiceItemRequest request) {
        InvoiceItem item = getById(id);
        Long previousInvoiceId = item.getInvoice().getId();
        validateEditableInvoice(item.getInvoice());
        item = toEntity(item, request);
        InvoiceItem saved = repository.save(item);
        recalculateInvoiceTotals(saved.getInvoice().getId());
        if (!previousInvoiceId.equals(saved.getInvoice().getId())) {
            recalculateInvoiceTotals(previousInvoiceId);
        }
        return mapper.toInvoiceItemResponse(repository.findDetailedById(saved.getId()).orElse(saved));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        InvoiceItem item = getById(id);
        Long invoiceId = item.getInvoice().getId();
        validateEditableInvoice(item.getInvoice());
        repository.delete(item);
        repository.flush();
        recalculateInvoiceTotals(invoiceId);
    }

    private InvoiceItem toEntity(InvoiceItem item, InvoiceItemRequest request) {
        item.setInvoice(resolveInvoice(request.invoiceId()));
        item.setProduct(resolveProduct(request.productId()));
        item.setService(resolveService(request.serviceId()));
        if (item.getProduct() == null && item.getService() == null) {
            throw new IllegalArgumentException("El item debe estar asociado a un producto o servicio.");
        }
        item.setDescription(trim(request.description()));
        item.setQuantity(request.quantity());
        item.setUnitPrice(request.unitPrice());
        item.setDiscount(defaultAmount(request.discount(), BigDecimal.ZERO));
        item.setTaxAmount(defaultAmount(request.taxAmount(), BigDecimal.ZERO));
        item.setSubtotal(calculateLineTotal(item));
        return item;
    }

    private Invoice resolveInvoice(Long invoiceId) {
        if (invoiceId == null) {
            throw new IllegalArgumentException("La factura del item es obligatoria.");
        }

        Invoice invoice = invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada para el item."));
        validateEditableInvoice(invoice);
        return invoice;
    }

    private Product resolveProduct(Long productId) {
        if (productId == null) {
            return null;
        }

        return productRepository.findById(productId)
            .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado para el item de factura."));
    }

    private com.programa.AutoGuest.entity.Service resolveService(Long serviceId) {
        if (serviceId == null) {
            return null;
        }

        return serviceRepository.findById(serviceId)
            .orElseThrow(() -> new IllegalArgumentException("Servicio no encontrado para el item de factura."));
    }

    private void validateEditableInvoice(Invoice invoice) {
        if (invoice.getStatus() == InvoiceStatus.PAID || invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new IllegalStateException("No se pueden modificar items de una factura pagada o cancelada.");
        }
    }

    private void recalculateInvoiceTotals(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new IllegalArgumentException("Factura no encontrada para recalcular totales."));
        List<InvoiceItem> items = repository.findByInvoiceIdOrderById(invoiceId);

        BigDecimal subtotal = items.stream()
            .map(item -> item.getUnitPrice().multiply(item.getQuantity()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discountTotal = items.stream()
            .map(InvoiceItem::getDiscount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxTotal = items.stream()
            .map(InvoiceItem::getTaxAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        invoice.setSubtotal(subtotal);
        invoice.setDiscountTotal(discountTotal);
        invoice.setTaxTotal(taxTotal);
        invoice.setTotal(subtotal.subtract(discountTotal).add(taxTotal));
        invoiceRepository.save(invoice);
    }

    private BigDecimal calculateLineTotal(InvoiceItem item) {
        BigDecimal base = item.getUnitPrice().multiply(item.getQuantity());
        if (item.getDiscount().compareTo(base) > 0) {
            throw new IllegalArgumentException("El descuento del item no puede superar el subtotal.");
        }
        return base.subtract(item.getDiscount()).add(item.getTaxAmount());
    }

    private BigDecimal defaultAmount(BigDecimal value, BigDecimal defaultValue) {
        return value != null ? value : defaultValue;
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }
}
