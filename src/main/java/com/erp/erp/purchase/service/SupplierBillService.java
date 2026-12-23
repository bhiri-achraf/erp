package com.erp.erp.purchase.service;

import com.erp.erp.accounting.entity.JournalSource;
import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.partner.entity.Partner;
import com.erp.erp.purchase.dto.SupplierBillRequest;
import com.erp.erp.purchase.dto.SupplierBillResponse;
import com.erp.erp.purchase.dto.SupplierBillSummary;
import com.erp.erp.purchase.entity.PurchaseOrder;
import com.erp.erp.purchase.entity.SupplierBill;
import com.erp.erp.purchase.repository.PurchaseOrderRepository;
import com.erp.erp.purchase.repository.SupplierBillRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static com.erp.erp.common.text.Texts.textOrNull;
import static com.erp.erp.common.text.Texts.upperOrNull;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierBillService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "orderNumber", "purchaseOrder.number",
            "supplierName", "supplier.name",
            "supplierReference", "supplierReference",
            "billDate", "billDate",
            "dueDate", "dueDate",
            "total", "total"
    );

    private final SupplierBillRepository supplierBillRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<SupplierBillSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(supplierBillRepository.findAll(pageable).map(SupplierBillSummary::from));
    }

    public List<SupplierBillSummary> findOpen(Long supplierId) {
        return supplierBillRepository.findOpen(supplierId).stream().map(SupplierBillSummary::from).toList();
    }

    public SupplierBillResponse findOne(Long id) {
        return supplierBillRepository.findWithLinesById(id)
                .map(SupplierBillResponse::from)
                .orElseThrow(() -> new NotFoundException("Supplier bill not found"));
    }

    @Transactional
    public SupplierBillResponse create(SupplierBillRequest request, Long userId) {
        // locked: the same goods can't be billed twice at the same moment
        PurchaseOrder order = lockOrder(request.purchaseOrderId());
        // "f-15" and "F-15" are the same paper
        String reference = upperOrNull(request.supplierReference());
        requireNewReference(order.getSupplier(), reference);

        SupplierBill bill = new SupplierBill(numberSequenceService.next("SUPPLIER_BILL"), order, reference,
                request.billDate(), request.dueDate(), textOrNull(request.notes()),
                userRepository.getReferenceById(userId));
        request.lines().forEach(line -> bill.addLine(line.orderLineId(), line.quantity()));
        bill.matchTotal(request.total());
        supplierBillRepository.save(bill); // first, so it has an id
        autoEntryService.write(bill);
        return SupplierBillResponse.from(bill);
    }

    @Transactional
    public SupplierBillResponse cancel(Long id, Long userId) {
        SupplierBill bill = supplierBillRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Supplier bill not found"));
        lockOrder(bill.getPurchaseOrder().getId());
        bill.cancel();
        autoEntryService.takeBack(JournalSource.SUPPLIER_BILL, id, userId);
        return SupplierBillResponse.from(bill);
    }

    private PurchaseOrder lockOrder(Long id) {
        return purchaseOrderRepository.findLockedById(id)
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
    }

    private void requireNewReference(Partner supplier, String reference) {
        if (supplierBillRepository.existsBySupplierIdAndSupplierReferenceAndCancelledAtIsNull(
                supplier.getId(), reference)) {
            throw new ConflictException("Bill " + reference + " of " + supplier.getName() + " is already entered");
        }
    }
}
