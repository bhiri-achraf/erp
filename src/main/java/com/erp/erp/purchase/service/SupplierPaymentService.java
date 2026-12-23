package com.erp.erp.purchase.service;

import com.erp.erp.accounting.entity.JournalSource;
import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.partner.repository.PartnerRepository;
import com.erp.erp.purchase.dto.SupplierPaymentLineRequest;
import com.erp.erp.purchase.dto.SupplierPaymentRequest;
import com.erp.erp.purchase.dto.SupplierPaymentResponse;
import com.erp.erp.purchase.dto.SupplierPaymentSummary;
import com.erp.erp.purchase.entity.SupplierBill;
import com.erp.erp.purchase.entity.SupplierPayment;
import com.erp.erp.purchase.repository.SupplierBillRepository;
import com.erp.erp.purchase.repository.SupplierPaymentRepository;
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
public class SupplierPaymentService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "supplierName", "supplier.name",
            "paymentDate", "paymentDate",
            "method", "method",
            "amount", "amount"
    );

    private final SupplierPaymentRepository supplierPaymentRepository;
    private final SupplierBillRepository supplierBillRepository;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<SupplierPaymentSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(supplierPaymentRepository.findAll(pageable).map(SupplierPaymentSummary::from));
    }

    public SupplierPaymentResponse findOne(Long id) {
        return supplierPaymentRepository.findWithLinesById(id)
                .map(SupplierPaymentResponse::from)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }

    @Transactional
    public SupplierPaymentResponse create(SupplierPaymentRequest request, Long userId) {
        Partner supplier = partnerRepository.findById(request.supplierId())
                .orElseThrow(() -> new NotFoundException("Supplier not found"));

        SupplierPayment payment = new SupplierPayment(numberSequenceService.next("SUPPLIER_PAYMENT"), supplier,
                request.paymentDate(), request.method(), textOrNull(request.reference()),
                textOrNull(request.notes()), userRepository.getReferenceById(userId));
        // always lock the bills in the same order, or two payments can wait for each other forever
        request.lines().stream()
                .sorted(Comparator.comparing(SupplierPaymentLineRequest::billId))
                .forEach(line -> payment.addLine(lockBill(line.billId()), line.amount()));
        supplierPaymentRepository.save(payment); // first, so it has an id
        autoEntryService.write(payment);
        return SupplierPaymentResponse.from(payment);
    }

    @Transactional
    public SupplierPaymentResponse cancel(Long id, Long userId) {
        SupplierPayment payment = supplierPaymentRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
        payment.getLines().stream()
                .map(line -> line.getSupplierBill().getId())
                .sorted()
                .forEach(this::lockBill);
        payment.cancel();
        autoEntryService.takeBack(JournalSource.SUPPLIER_PAYMENT, id, userId);
        return SupplierPaymentResponse.from(payment);
    }

    private SupplierBill lockBill(Long id) {
        return supplierBillRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Supplier bill not found"));
    }
}
