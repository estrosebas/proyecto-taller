package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.InvoiceResponse;
import com.programa.AutoGuest.dto.request.InvoiceRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import com.programa.AutoGuest.mapper.BillingResponseMapper;
import com.programa.AutoGuest.repository.CustomerRepository;
import com.programa.AutoGuest.repository.InvoiceItemRepository;
import com.programa.AutoGuest.repository.InvoiceRepository;
import com.programa.AutoGuest.repository.PaymentRepository;
import com.programa.AutoGuest.repository.WorkOrderRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InvoiceServiceTest {

    @Test
    void createCalculatesTotalAndGeneratesInvoiceNumber() {
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        InvoiceService invoiceService = new InvoiceService(
            invoiceRepository,
            customerRepository,
            mock(WorkOrderRepository.class),
            mock(InvoiceItemRepository.class),
            mock(PaymentRepository.class),
            new BillingResponseMapper()
        );
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.existsByInvoiceNumberIgnoreCase(anyString())).thenReturn(false);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceResponse invoice = invoiceService.create(new InvoiceRequest(
            null,
            1L,
            null,
            null,
            null,
            InvoiceStatus.ISSUED,
            new BigDecimal("100.00"),
            new BigDecimal("10.00"),
            new BigDecimal("18.00"),
            null
        ));

        assertThat(invoice.invoiceNumber()).startsWith("INV-");
        assertThat(invoice.total()).isEqualByComparingTo("108.00");
    }

    @Test
    void createRejectsDiscountGreaterThanSubtotal() {
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        InvoiceService invoiceService = new InvoiceService(
            invoiceRepository,
            customerRepository,
            mock(WorkOrderRepository.class),
            mock(InvoiceItemRepository.class),
            mock(PaymentRepository.class),
            new BillingResponseMapper()
        );
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.existsByInvoiceNumberIgnoreCase(anyString())).thenReturn(false);

        assertThatThrownBy(() -> invoiceService.create(new InvoiceRequest(
            null,
            1L,
            null,
            null,
            null,
            InvoiceStatus.ISSUED,
            new BigDecimal("50.00"),
            new BigDecimal("60.00"),
            BigDecimal.ZERO,
            null
        )))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("descuento");
    }

    @Test
    void deleteRejectsInvoiceWithItems() {
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        InvoiceItemRepository invoiceItemRepository = mock(InvoiceItemRepository.class);
        PaymentRepository paymentRepository = mock(PaymentRepository.class);
        InvoiceService invoiceService = new InvoiceService(
            invoiceRepository,
            mock(CustomerRepository.class),
            mock(WorkOrderRepository.class),
            invoiceItemRepository,
            paymentRepository,
            new BillingResponseMapper()
        );
        Invoice invoice = new Invoice();
        invoice.setId(7L);
        invoice.setStatus(InvoiceStatus.ISSUED);

        when(invoiceRepository.findById(7L)).thenReturn(Optional.of(invoice));
        when(paymentRepository.existsByInvoiceId(7L)).thenReturn(false);
        when(invoiceItemRepository.existsByInvoiceId(7L)).thenReturn(true);

        assertThatThrownBy(() -> invoiceService.deleteById(7L))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("items");
    }
}
