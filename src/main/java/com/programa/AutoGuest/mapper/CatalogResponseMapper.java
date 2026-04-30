package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.ProductCategoryResponse;
import com.programa.AutoGuest.dto.ProductResponse;
import com.programa.AutoGuest.dto.ServiceCategoryResponse;
import com.programa.AutoGuest.dto.ServiceResponse;
import com.programa.AutoGuest.dto.SupplierResponse;
import com.programa.AutoGuest.entity.Product;
import com.programa.AutoGuest.entity.ProductCategory;
import com.programa.AutoGuest.entity.ServiceCategory;
import com.programa.AutoGuest.entity.Supplier;
import org.springframework.stereotype.Component;

@Component
public class CatalogResponseMapper {

    public ProductCategoryResponse toProductCategoryResponse(ProductCategory category) {
        if (category == null) {
            return null;
        }

        return new ProductCategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }

    public ProductResponse toProductResponse(Product product) {
        if (product == null) {
            return null;
        }

        ProductCategory category = product.getCategory();
        Supplier supplier = product.getSupplier();

        return new ProductResponse(
            product.getId(),
            category != null ? category.getId() : null,
            category != null ? category.getName() : null,
            supplier != null ? supplier.getId() : null,
            supplier != null ? supplier.getBusinessName() : null,
            product.getSku(),
            product.getName(),
            product.getDescription(),
            product.getUnitPrice(),
            product.getCostPrice(),
            product.getMinimumStock(),
            product.getActive()
        );
    }

    public ServiceCategoryResponse toServiceCategoryResponse(ServiceCategory category) {
        if (category == null) {
            return null;
        }

        return new ServiceCategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }

    public ServiceResponse toServiceResponse(com.programa.AutoGuest.entity.Service service) {
        if (service == null) {
            return null;
        }

        ServiceCategory category = service.getCategory();

        return new ServiceResponse(
            service.getId(),
            category != null ? category.getId() : null,
            category != null ? category.getName() : null,
            service.getName(),
            service.getDescription(),
            service.getBasePrice(),
            service.getEstimatedMinutes(),
            service.getActive()
        );
    }

    public SupplierResponse toSupplierResponse(Supplier supplier) {
        if (supplier == null) {
            return null;
        }

        return new SupplierResponse(
            supplier.getId(),
            supplier.getBusinessName(),
            supplier.getRuc(),
            supplier.getContactName(),
            supplier.getPhone(),
            supplier.getEmail(),
            supplier.getAddress()
        );
    }
}
