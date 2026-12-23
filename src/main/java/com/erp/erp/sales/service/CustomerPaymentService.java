package com.erp.erp.sales.service;

import com.erp.erp.accounting.entity.JournalSource;
import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.sales.dto.CustomerPaymentLineRequest;
import com.erp.erp.sales.dto.CustomerPaymentRequest;
import com.erp.erp.sales.dto.CustomerPaymentResponse;
import com.erp.erp.sales.dto.CustomerPaymentSummary;
import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.sales.entity.CustomerPayment;
import com.erp.erp.sales.repository.CustomerInvoiceRepository;
import com.erp.erp.sales.repository.CustomerPaymentRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Map;

import static com.erp.erp.common.text.Texts.textOrNull;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerPaymentService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "customerName", "customer.name",
            "paymentDate", "paymentDate",
            "method", "method",
            "amount", "amount"
    );

    private final CustomerPaymentRepository customerPaymentRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<CustomerPaymentSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(customerPaymentRepository.findAll(pageable).map(CustomerPaymentSummary::from));
    }

    public CustomerPaymentResponse findOne(Long id) {
        return customerPaymentRepository.findWithLinesById(id)
                .map(CustomerPaymentResponse::from)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }

    @Transactional
    public CustomerPaymentResponse create(CustomerPaymentRequest request, Long userId) {
        Partner customer = partnerRepository.findById(request.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        CustomerPayment payment = new CustomerPayment(numberSequenceService.next("CUSTOMER_PAYMENT"), customer,
                request.paymentDate(), request.method(), textOrNull(request.reference()),
                textOrNull(request.notes()), userRepository.getReferenceById(userId));
        // always lock the invoices in the same order, or two payments can wait for each other forever
        request.lines().stream()
                .sorted(Comparator.comparing(CustomerPaymentLineRequest::invoiceId))
                .forEach(line -> payment.addLine(lockInvoice(line.invoiceId()), line.amount()));
        customerPaymentRepository.save(payment); // first, so it has an id
        autoEntryService.write(payment);
        return CustomerPaymentResponse.from(payment);
    }

    @Transactional
    public CustomerPaymentResponse cancel(Long id, Long userId) {
        CustomerPayment payment = customerPaymentRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        payment.getLines().stream()
                .map(line -> line.getCustomerInvoice().getId())
                .sorted()
                .forEach(this::lockInvoice);
        payment.cancel();
        autoEntryService.takeBack(JournalSource.CUSTOMER_PAYMENT, id, userId);
        return CustomerPaymentResponse.from(payment);
    }

    private CustomerInvoice lockInvoice(Long id) {
        return customerInvoiceRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }
}
