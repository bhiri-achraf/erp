package com.erp.erp.sales.service;

import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.sales.dto.*;
import com.erp.erp.sales.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Only reads: the links between the documents, for the order page and the invoice page
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LinkedDocumentsService {
    private final SalesOrderRepository salesOrderRepository;
    private final DeliveryRepository deliveryRepository;
    private final CustomerReturnRepository customerReturnRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final CustomerPaymentRepository customerPaymentRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final CustomerRefundRepository customerRefundRepository;

    public SalesOrderDocuments ofOrder(Long orderId) {
        if (!salesOrderRepository.existsById(orderId)) {
            throw new NotFoundException("Sales order not found");
        }
        return new SalesOrderDocuments(
                deliveryRepository.findBySalesOrderIdOrderById(orderId).stream()
                        .map(DeliverySummary::from).toList(),
                customerReturnRepository.findByDeliverySalesOrderIdOrderById(orderId).stream()
                        .map(CustomerReturnSummary::from).toList(),
                customerInvoiceRepository.findBySalesOrderIdOrderById(orderId).stream()
                        .map(CustomerInvoiceSummary::from).toList()
        );
    }

    public CustomerInvoiceDocuments ofInvoice(Long invoiceId) {
        if (!customerInvoiceRepository.existsById(invoiceId)) {
            throw new NotFoundException("Invoice not found");
        }
        return new CustomerInvoiceDocuments(
                customerPaymentRepository.findByInvoice(invoiceId),
                creditNoteRepository.findByCustomerInvoiceIdOrderById(invoiceId).stream()
                        .map(CreditNoteSummary::from).toList(),
                customerRefundRepository.findByCustomerInvoiceIdOrderById(invoiceId).stream()
                        .map(CustomerRefundSummary::from).toList()
        );
    }
}
