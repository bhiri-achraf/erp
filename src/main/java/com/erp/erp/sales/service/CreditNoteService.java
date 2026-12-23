package com.erp.erp.sales.service;

import com.erp.erp.accounting.service.AutoEntryService;
import com.erp.erp.common.exception.ConflictException;
import com.erp.erp.common.exception.NotFoundException;
import com.erp.erp.common.web.PageResponse;
import com.erp.erp.common.web.Paging;
import com.erp.erp.sales.dto.CreditNoteRequest;
import com.erp.erp.sales.dto.CreditNoteResponse;
import com.erp.erp.sales.dto.CreditNoteSummary;
import com.erp.erp.sales.entity.CreditNote;
import com.erp.erp.sales.entity.CustomerInvoice;
import com.erp.erp.sales.repository.CreditNoteRepository;
import com.erp.erp.sales.repository.CustomerInvoiceRepository;
import com.erp.erp.sequence.service.NumberSequenceService;
import com.erp.erp.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CreditNoteService {
    private static final Map<String, String> SORTABLE = Map.of(
            "number", "number",
            "invoiceNumber", "customerInvoice.number",
            "customerName", "customerInvoice.customerName",
            "issueDate", "issueDate",
            "total", "total"
    );

    private final CreditNoteRepository creditNoteRepository;
    private final CustomerInvoiceRepository customerInvoiceRepository;
    private final UserRepository userRepository;
    private final NumberSequenceService numberSequenceService;
    private final AutoEntryService autoEntryService;

    public PageResponse<CreditNoteSummary> findAll(int page, int size, String sort) {
        Pageable pageable = Paging.of(page, size, sort, SORTABLE, Sort.by("id").descending());
        return PageResponse.from(creditNoteRepository.findAll(pageable).map(CreditNoteSummary::from));
    }

    public CreditNoteResponse findOne(Long id) {
        return creditNoteRepository.findWithLinesById(id)
                .map(CreditNoteResponse::from)
                .orElseThrow(() -> new NotFoundException("Credit note not found"));
    }

    @Transactional
    public CreditNoteResponse create(CreditNoteRequest request, Long userId) {
        // locked: a payment and a credit note can't both take the last 100
        CustomerInvoice invoice = customerInvoiceRepository.findLockedById(request.invoiceId())
                .orElseThrow(() -> new NotFoundException("Invoice not found"));

        CreditNote note = new CreditNote(numberSequenceService.next("CREDIT_NOTE"), invoice, LocalDate.now(),
                request.reason().trim(), userRepository.getReferenceById(userId));
        request.lines().forEach(line -> note.addLine(line.invoiceLineId(), line.quantity()));
        if (note.getTotal().signum() == 0) {
            throw new ConflictException("These lines are free: there is nothing to credit");
        }
        creditNoteRepository.save(note); // first, so it has an id
        autoEntryService.write(note);
        return CreditNoteResponse.from(note);
    }
}
