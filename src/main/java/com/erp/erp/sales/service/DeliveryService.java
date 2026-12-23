package com.erp.erp.sales.service;

import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.entity.Delivery;
import com.erp.erp.sales.entity.DeliveryLine;
import com.erp.erp.sales.entity.SalesOrder;
import com.erp.erp.sales.repository.DeliveryRepository;
import com.erp.erp.sales.repository.SalesOrderRepository;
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
public class DeliveryService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "orderNumber", "salesOrder.number",
            "customerName", "salesOrder.customer.name",
            "deliveryDate", "deliveryDate"
    );

    private final DeliveryRepository deliveryRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final StockService stockService;

    public PageResponse<DeliverySummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(deliveryRepository.findAll(pageable).map(DeliverySummary::from));
    }

    public DeliveryResponse findOne(Long id) {
        return deliveryRepository.findWithLinesById(id)
                .map(DeliveryResponse::from)
                .orElseThrow(() -> new NotFoundException("Delivery not found"));
    }

    @Transactional
    public DeliveryResponse create(DeliveryRequest request, Long userId) {
        SalesOrder order = salesOrderRepository.findLockedById(request.salesOrderId())
                .orElseThrow(() -> new NotFoundException("Sales order not found"));
        User user = userRepository.getReferenceById(userId);

        Delivery delivery = new Delivery(numberSequenceService.next("DELIVERY"), order,
                request.deliveryDate(), textOrNull(request.notes()), user);
        request.lines().forEach(line -> delivery.addLine(line.orderLineId(), line.quantity()));
        deliveryRepository.save(delivery);

        // the same product order as a sales order, or the two can wait for each other forever
        delivery.getLines().stream()
                .sorted(Comparator.comparing((DeliveryLine line) -> line.getSalesOrderLine().getProduct().getId()))
                .forEach(line -> stockService.deliver(line, user));
        return DeliveryResponse.from(delivery);
    }
}
