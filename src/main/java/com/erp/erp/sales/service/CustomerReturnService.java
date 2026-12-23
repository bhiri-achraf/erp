package com.erp.erp.sales.service;

import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sales.dto.CustomerReturnRequest;
import com.erp.erp.sales.dto.CustomerReturnResponse;
import com.erp.erp.sales.dto.CustomerReturnSummary;
import com.erp.erp.sales.entity.CustomerReturn;
import com.erp.erp.sales.entity.CustomerReturnLine;
import com.erp.erp.sales.entity.Delivery;
import com.erp.erp.sales.repository.CustomerReturnRepository;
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

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerReturnService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "deliveryNumber", "delivery.number",
            "customerName", "delivery.salesOrder.customer.name",
            "returnDate", "returnDate"
    );

    private final CustomerReturnRepository customerReturnRepository;
    private final DeliveryRepository deliveryRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final StockService stockService;

    public PageResponse<CustomerReturnSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(customerReturnRepository.findAll(pageable).map(CustomerReturnSummary::from));
    }

    public CustomerReturnResponse findOne(Long id) {
        return customerReturnRepository.findWithLinesById(id)
                .map(CustomerReturnResponse::from)
                .orElseThrow(() -> new NotFoundException("Return not found"));
    }

    @Transactional
    public CustomerReturnResponse create(CustomerReturnRequest request, Long userId) {
        Delivery delivery = deliveryRepository.findById(request.deliveryId())
                .orElseThrow(() -> new NotFoundException("Delivery not found"));
        // The order, not the delivery: an invoice locks the order too, so the two can't use the same goods.
        // The lines are read after this lock.
        salesOrderRepository.findLockedById(delivery.getSalesOrder().getId());
        User user = userRepository.getReferenceById(userId);

        CustomerReturn customerReturn = new CustomerReturn(numberSequenceService.next("CUSTOMER_RETURN"), delivery,
                request.returnDate(), request.reason().trim(), user);
        request.lines().forEach(line -> customerReturn.addLine(line.deliveryLineId(), line.quantity()));
        customerReturnRepository.save(customerReturn);

        // the same product order as a delivery, or the two can wait for each other forever
        customerReturn.getLines().stream()
                .sorted(Comparator.comparing((CustomerReturnLine line) ->
                        line.getDeliveryLine().getSalesOrderLine().getProduct().getId()))
                .forEach(line -> stockService.takeBack(line, user));
        return CustomerReturnResponse.from(customerReturn);
    }
}
