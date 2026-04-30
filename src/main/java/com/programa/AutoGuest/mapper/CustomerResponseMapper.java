package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.CustomerResponse;
import com.programa.AutoGuest.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerResponseMapper {

    public CustomerResponse toCustomerResponse(Customer customer) {
        if (customer == null) {
            return null;
        }

        return new CustomerResponse(
            customer.getId(),
            customer.getFirstName(),
            customer.getLastName(),
            ResponseFormatters.formatCustomer(customer),
            customer.getDocumentNumber(),
            customer.getPhone(),
            customer.getEmail(),
            customer.getAddress(),
            customer.getActive(),
            customer.getNotes()
        );
    }
}
