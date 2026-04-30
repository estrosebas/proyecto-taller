package com.programa.AutoGuest.mapper;

import com.programa.AutoGuest.dto.BranchResponse;
import com.programa.AutoGuest.dto.CompanyConfigResponse;
import com.programa.AutoGuest.dto.WarehouseResponse;
import com.programa.AutoGuest.entity.Branch;
import com.programa.AutoGuest.entity.CompanyConfig;
import com.programa.AutoGuest.entity.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class OrganizationResponseMapper {

    public BranchResponse toBranchResponse(Branch branch) {
        if (branch == null) {
            return null;
        }

        return new BranchResponse(
            branch.getId(),
            branch.getName(),
            branch.getAddress(),
            branch.getCity(),
            branch.getPhone(),
            branch.getEmail(),
            branch.getActive()
        );
    }

    public CompanyConfigResponse toCompanyConfigResponse(CompanyConfig config) {
        if (config == null) {
            return null;
        }

        return new CompanyConfigResponse(
            config.getId(),
            config.getBusinessName(),
            config.getTradeName(),
            config.getRuc(),
            config.getAddress(),
            config.getPhone(),
            config.getEmail(),
            config.getCurrency(),
            config.getTaxRate(),
            config.getLogoUrl()
        );
    }

    public WarehouseResponse toWarehouseResponse(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }

        Branch branch = warehouse.getBranch();

        return new WarehouseResponse(
            warehouse.getId(),
            branch != null ? branch.getId() : null,
            branch != null ? branch.getName() : null,
            warehouse.getName(),
            warehouse.getDescription(),
            warehouse.getActive()
        );
    }
}
