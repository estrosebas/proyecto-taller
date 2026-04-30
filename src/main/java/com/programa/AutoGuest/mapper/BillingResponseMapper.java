package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.InvoiceItemResponse;
import com.programa.AutoGuest.dto.InvoiceResponse;
import com.programa.AutoGuest.dto.PaymentResponse;
import com.programa.AutoGuest.entity.Customer;
import com.programa.AutoGuest.entity.Invoice;
import com.programa.AutoGuest.entity.InvoiceItem;
import com.programa.AutoGuest.entity.Payment;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.WorkOrder;
import org.springframework.stereotype.Component;

@Component
public class BillingResponseMapper {

    public InvoiceResponse toInvoiceResponse(Invoice invoice) {
        if (invoice == null) {
            return null;
        }

        WorkOrder workOrder = invoice.getWorkOrder();
        Customer customer = invoice.getCustomer();

        return new InvoiceResponse(
            invoice.getId(),
            workOrder != null ? workOrder.getId() : null,
            workOrder != null ? workOrder.getOrderNumber() : null,
            customer != null ? customer.getId() : null,
            ResponseFormatters.formatCustomer(customer),
            invoice.getInvoiceNumber(),
            invoice.getIssueDate(),
            invoice.getDueDate(),
            invoice.getStatus(),
            invoice.getSubtotal(),
            invoice.getDiscountTotal(),
            invoice.getTaxTotal(),
            invoice.getTotal(),
            invoice.getNotes()
        );
    }

    public InvoiceItemResponse toInvoiceItemResponse(InvoiceItem item) {
        if (item == null) {
            return null;
        }

        Invoice invoice = item.getInvoice();
        Product product = item.getProduct();
        com.programa.AutoGuest.entity.Service service = item.getService();

        return new InvoiceItemResponse(
            item.getId(),
            invoice != null ? invoice.getId() : null,
            invoice != null ? invoice.getInvoiceNumber() : null,
            product != null ? product.getId() : null,
            product != null ? product.getName() : null,
            service != null ? service.getId() : null,
            service != null ? service.getName() : null,
            item.getDescription(),
            item.getQuantity(),
            item.getUnitPrice(),
            item.getDiscount(),
            item.getTaxAmount(),
            item.getSubtotal()
        );
    }

    public PaymentResponse toPaymentResponse(Payment payment) {
        if (payment == null) {
            return null;
        }

        Invoice invoice = payment.getInvoice();

        return new PaymentResponse(
            payment.getId(),
            invoice != null ? invoice.getId() : null,
            invoice != null ? invoice.getInvoiceNumber() : null,
            payment.getPaymentDate(),
            payment.getMethod(),
            payment.getStatus(),
            payment.getAmount(),
            payment.getReferenceNumber(),
            payment.getNotes()
        );
    }
}
