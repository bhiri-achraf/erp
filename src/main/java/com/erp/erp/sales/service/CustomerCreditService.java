package com.erp.erp.sales.service;

import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.sales.dto.CustomerCredit;
import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.repository.CustomerCreditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerCreditService {

    private final CustomerCreditRepository customerCreditRepository;
    private final PartnerRepository partnerRepository;

    public CustomerCredit findOne(Long customerId) {
        return customerCreditRepository.findCredit(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
    }

    // call it after order.confirm(): this order is then already counted in "used"
    @Transactional
    public void check(SalesOrder order) {
        // locked: two orders of one customer can't both take the last credit
        Partner customer = partnerRepository.findLockedById(order.getCustomer().getId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));
        CustomerCredit credit = findOne(customer.getId());
        if (credit.creditLimit() == null || credit.getAvailable().signum() >= 0) {
            return;
        }
        BigDecimal before = credit.getAvailable().add(order.getTotal());
        throw new ConflictException(customer.getName() + " has " + before.max(BigDecimal.ZERO).toPlainString()
                + " of credit left, and this order is " + order.getTotal().toPlainString());
    }
}
