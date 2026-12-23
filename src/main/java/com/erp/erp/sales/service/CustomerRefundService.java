package com.erp.erp.sales.service;

import com.erp.erp.accounting.entity.JournalSource;
import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sales.dto.CustomerRefundRequest;
import com.erp.erp.sales.dto.CustomerRefundResponse;
import com.erp.erp.sales.dto.CustomerRefundSummary;
import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.sales.entity.CustomerRefund;
import com.erp.erp.sales.repository.CustomerInvoiceRepository;
import com.erp.erp.sales.repository.CustomerRefundRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static com.erp.erp.common.text.Texts.textOrNull;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerRefundService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "invoiceNumber", "customerInvoice.number",
            "customerName", "customerInvoice.customerName",
            "refundDate", "refundDate",
            "method", "method",
            "amount", "amount"
    );

    private final CustomerRefundRepository customerRefundRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<CustomerRefundSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(customerRefundRepository.findAll(pageable).map(CustomerRefundSummary::from));
    }

    public CustomerRefundResponse findOne(Long id) {
        return customerRefundRepository.findDetailById(id)
                .map(CustomerRefundResponse::from)
                .orElseThrow(() -> new NotFoundException("Refund not found"));
    }

    @Transactional
    public CustomerRefundResponse create(CustomerRefundRequest request, Long userId) {
        // locked: two clicks at the same moment can't give the money back twice
        CustomerInvoice invoice = lockInvoice(request.invoiceId());
        CustomerRefund refund = new CustomerRefund(numberSequenceService.next("CUSTOMER_REFUND"), invoice,
                request.refundDate(), request.method(), textOrNull(request.reference()), request.amount(),
                textOrNull(request.notes()), userRepository.getReferenceById(userId));
        customerRefundRepository.save(refund); // first, so it has an id
        autoEntryService.write(refund);
        return CustomerRefundResponse.from(refund);
    }

    @Transactional
    public CustomerRefundResponse cancel(Long id, Long userId) {
        CustomerRefund refund = customerRefundRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Refund not found"));
        lockInvoice(refund.getCustomerInvoice().getId());
        refund.cancel();
        autoEntryService.takeBack(JournalSource.CUSTOMER_REFUND, id, userId);
        return CustomerRefundResponse.from(refund);
    }

    private CustomerInvoice lockInvoice(Long id) {
        return customerInvoiceRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }
}
