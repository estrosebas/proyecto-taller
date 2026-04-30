package com.programa.AutoGuest.service;

import com.programa.AutoGuest.mapper.OrganizationResponseMapper;
import com.programa.AutoGuest.dto.CompanyConfigResponse;
import com.programa.AutoGuest.dto.request.CompanyConfigRequest;
import com.programa.AutoGuest.entity.CompanyConfig;
import com.programa.AutoGuest.repository.CompanyConfigRepository;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyConfigService extends AbstractCrudService<CompanyConfig, Long> {

    private final CompanyConfigRepository repository;
    private final OrganizationResponseMapper mapper;

    public CompanyConfigService(CompanyConfigRepository repository, OrganizationResponseMapper mapper) {
        super(repository);
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public Page<CompanyConfigResponse> findAllResponses(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toCompanyConfigResponse);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<CompanyConfigResponse> findResponseById(Long id) {
        return repository.findById(id).map(mapper::toCompanyConfigResponse);
    }

    @Transactional
    public CompanyConfigResponse create(CompanyConfigRequest request) {
        CompanyConfig config = new CompanyConfig();
        applyRequest(config, request);
        return mapper.toCompanyConfigResponse(repository.save(config));
    }

    @Transactional
    public CompanyConfigResponse update(Long id, CompanyConfigRequest request) {
        CompanyConfig config = getById(id);
        applyRequest(config, request);
        return mapper.toCompanyConfigResponse(repository.save(config));
    }

    private void applyRequest(CompanyConfig config, CompanyConfigRequest request) {
        config.setBusinessName(trimToNull(request.businessName()));
        config.setTradeName(trimToNull(request.tradeName()));
        config.setRuc(trimToNull(request.ruc()));
        config.setAddress(trimToNull(request.address()));
        config.setPhone(trimToNull(request.phone()));
        config.setEmail(trimToNull(request.email()));
        config.setCurrency(defaultText(request.currency(), "PEN"));
        config.setTaxRate(request.taxRate() != null ? request.taxRate() : BigDecimal.ZERO);
        config.setLogoUrl(trimToNull(request.logoUrl()));
    }

    private String defaultText(String value, String defaultValue) {
        String trimmed = trimToNull(value);
        return trimmed != null ? trimmed : defaultValue;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
