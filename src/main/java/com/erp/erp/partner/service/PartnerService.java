package com.erp.erp.partner.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.dto.PartnerRequest;
import com.erp.erp.partner.dto.PartnerResponse;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly=true)
@RequiredArgsConstructor
public class PartnerService {
    private static final Map<String,String> SORTABLE = Map.of(
            "code","code",
            "name","name",
            "city","city"
    );
    private final PartnerRepository partnerRepository;

    public PageResponse<PartnerResponse> findAll(int page,int size,String sort){
        Pageable pageable = Paging.of(page,size,sort,SORTABLE, Sort.by("name"));
        return PageResponse.from(partnerRepository.findAll(pageable).map(PartnerResponse::from));
    }
    @Transactional
    public PartnerResponse create(PartnerRequest request) {
        String taxId = upperOrNull(request.taxId());
        if (partnerRepository.existsByCode(upperOrNull(request.code()))) {
            throw new ConflictException("Partner code already exists");
        }
        if (taxId != null && partnerRepository.existsByTaxId(taxId)) {
            throw new ConflictException("Tax number already exists");
        }
        Partner partner = new Partner();
        apply(partner, request);
        return PartnerResponse.from(partnerRepository.save(partner));
    }

    @Transactional
    public PartnerResponse update(Long id, PartnerRequest request) {
        Partner partner = partnerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Partner not found"));

        String taxId = upperOrNull(request.taxId());
        if (partnerRepository.existsByCodeAndIdNot(upperOrNull(request.code()), id)) {
            throw new ConflictException("Partner code already exists");
        }
        if (taxId != null && partnerRepository.existsByTaxIdAndIdNot(taxId, id)) {
            throw new ConflictException("Tax number already exists");
        }

        apply(partner, request);
        return PartnerResponse.from(partner);
    }

    private void apply(Partner partner, PartnerRequest request) {
        partner.setCode(upperOrNull(request.code()));
        partner.setName(request.name().trim());
        partner.setCustomer(request.customer());
        partner.setSupplier(request.supplier());
        partner.setTaxId(upperOrNull(request.taxId()));
        partner.setEmail(textOrNull(request.email()));
        partner.setPhone(textOrNull(request.phone()));
        partner.setAddress(textOrNull(request.address()));
        partner.setCity(textOrNull(request.city()));
        partner.setCountry(textOrNull(request.country()));
        partner.setPaymentTermsDays(request.paymentTermsDays());
        partner.setCreditLimit(request.creditLimit());
        partner.setNotes(textOrNull(request.notes()));
    }




    // an empty field is "nothing", not ""
    private String textOrNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }

    private String upperOrNull(String text) {
        String clean = textOrNull(text);
        return clean == null ? null : clean.toUpperCase(Locale.ROOT);
    }
}
