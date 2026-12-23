package com.erp.erp.sales.service;

import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.Filters;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sales.dto.CustomerInvoiceRequest;
import com.erp.erp.sales.dto.CustomerInvoiceResponse;
import com.erp.erp.sales.dto.CustomerInvoiceSummary;
import com.erp.erp.sales.dto.InvoiceFilter;
import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.repository.CustomerInvoiceFilters;
import com.erp.erp.sales.repository.CustomerInvoiceRepository;
import com.erp.erp.sales.repository.SalesOrderRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.erp.erp.common.text.Texts.textOrNull;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerInvoiceService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "orderNumber", "salesOrder.number",
            "customerName", "customerName",
            "issueDate", "issueDate",
            "dueDate", "dueDate",
            "total", "total"
    );

    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<CustomerInvoiceSummary> findAll(int page, int size, String sort,
                                                        String search, InvoiceFilter filter) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        Specification<CustomerInvoice> filters = Specification.allOf(
                Filters.contains(search, "number", "customerName", "salesOrder.number"),
                CustomerInvoiceFilters.is(filter, LocalDate.now()));
        return PageResponse.from(customerInvoiceRepository.findAll(filters, pageable)
                .map(CustomerInvoiceSummary::from));
    }

    public List<CustomerInvoiceSummary> findOpen(Long customerId) {
        return customerInvoiceRepository.findOpen(customerId).stream().map(CustomerInvoiceSummary::from).toList();
    }

    public CustomerInvoiceResponse findOne(Long id) {
        return customerInvoiceRepository.findWithLinesById(id)
                .map(CustomerInvoiceResponse::from)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }

    @Transactional
    public CustomerInvoiceResponse create(CustomerInvoiceRequest request, Long userId) {
        // locked: two clicks at the same moment can't invoice the same goods twice
        SalesOrder order = salesOrderRepository.findLockedById(request.salesOrderId())
                .orElseThrow(() -> new NotFoundException("Sales order not found"));

        CustomerInvoice invoice = new CustomerInvoice(numberSequenceService.next("CUSTOMER_INVOICE"), order,
                LocalDate.now(), textOrNull(request.notes()), userRepository.getReferenceById(userId));
        customerInvoiceRepository.save(invoice); // first, so it has an id
        autoEntryService.write(invoice);
        return CustomerInvoiceResponse.from(invoice);
    }
}
