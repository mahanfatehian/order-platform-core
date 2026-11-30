package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PageResponse;
import com.orderprocessing.storeservice.dto.StockReceiptResponse;
import com.orderprocessing.storeservice.model.StockReceipt;
import com.orderprocessing.storeservice.repository.StockReceiptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockReceiptJournal {
    static final int MAX_PAGE_SIZE = 100;
    private final StockReceiptRepository receipts;

    public StockReceiptJournal(StockReceiptRepository receipts) {
        this.receipts = receipts;
    }

    @Transactional(readOnly = true)
    public PageResponse<StockReceiptResponse> list(int page, int size) {
        Pageable request = PageRequest.of(Math.max(page, 0), boundedSize(size), newestFirst());
        Page<StockReceipt> found = receipts.findAllByOrderByCreatedAtDescIdDesc(request);
        return PageResponse.from(found, StockReceiptResponse::from);
    }

    private static int boundedSize(int size) {
        if (size < 1) {
            return 1;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    static Sort newestFirst() {
        return Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));
    }
}
