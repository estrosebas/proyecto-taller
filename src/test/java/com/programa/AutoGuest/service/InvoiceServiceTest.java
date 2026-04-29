package com.programa.AutoGuest.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.programa.AutoGuest.dto.request.InvoiceRequest;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.enums.InvoiceStatus;
import com.programa.AutoGuest.repository.CustomerRepository;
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
            mock(PaymentRepository.class)
        );
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.existsByInvoiceNumberIgnoreCase(anyString())).thenReturn(false);
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Invoice invoice = invoiceService.create(new InvoiceRequest(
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

        assertThat(invoice.getInvoiceNumber()).startsWith("INV-");
        assertThat(invoice.getTotal()).isEqualByComparingTo("108.00");
    }

    @Test
    void createRejectsDiscountGreaterThanSubtotal() {
        InvoiceRepository invoiceRepository = mock(InvoiceRepository.class);
        CustomerRepository customerRepository = mock(CustomerRepository.class);
        InvoiceService invoiceService = new InvoiceService(
            invoiceRepository,
            customerRepository,
            mock(WorkOrderRepository.class),
            mock(PaymentRepository.class)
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
}
