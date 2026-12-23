package com.erp.erp.purchase.service;

import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.purchase.dto.*;
import com.erp.erp.purchase.entity.GoodsReceipt;
import com.erp.erp.purchase.entity.GoodsReceiptLine;
import com.erp.erp.purchase.entity.PurchaseOrder;
import com.erp.erp.purchase.repository.GoodsReceiptRepository;
import com.erp.erp.purchase.repository.PurchaseOrderRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.stock.service.StockService;
import com.erp.erp.user.entity.User;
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
public class GoodsReceiptService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "orderNumber", "purchaseOrder.number",
            "supplierName", "purchaseOrder.supplier.name",
            "receiptDate", "receiptDate"
    );

    private final GoodsReceiptRepository goodsReceiptRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final StockService stockService;

    public PageResponse<GoodsReceiptSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(goodsReceiptRepository.findAll(pageable).map(GoodsReceiptSummary::from));
    }

    public GoodsReceiptResponse findOne(Long id) {
        return goodsReceiptRepository.findWithLinesById(id)
                .map(GoodsReceiptResponse::from)
                .orElseThrow(() -> new NotFoundException("Goods receipt not found"));
    }

    @Transactional
    public GoodsReceiptResponse create(GoodsReceiptRequest request, Long userId) {
        PurchaseOrder order = purchaseOrderRepository.findLockedById(request.purchaseOrderId())
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
        User user = userRepository.getReferenceById(userId);

        GoodsReceipt receipt = new GoodsReceipt(numberSequenceService.next("GOODS_RECEIPT"), order,
                request.receiptDate(), textOrNull(request.notes()), user);
        request.lines().forEach(line -> receipt.addLine(line.orderLineId(), line.quantity()));
        goodsReceiptRepository.save(receipt);

        // the same product order as a sales order, or the two can wait for each other forever
        receipt.getLines().stream()
                .sorted(Comparator.comparing((GoodsReceiptLine line) -> line.getPurchaseOrderLine().getProduct().getId()))
                .forEach(line -> stockService.receive(line, user));
        return GoodsReceiptResponse.from(receipt);
    }
}
