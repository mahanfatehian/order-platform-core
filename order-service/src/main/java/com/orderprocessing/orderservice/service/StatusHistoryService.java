package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.model.OrderStatusHistory;
import com.orderprocessing.orderservice.repository.OrderStatusHistoryRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StatusHistoryService {
    private final OrderStatusHistoryRepository history;

    public StatusHistoryService(OrderStatusHistoryRepository history) {
        this.history = history;
    }

    @Transactional(readOnly = true)
    public StatusHistoryPage latest() {
        List<OrderStatusHistory> found = history.findAllByOrderByRecordedAtDesc(
                PageRequest.of(0, StatusHistoryPage.LIMIT + 1));
        boolean truncated = found.size() > StatusHistoryPage.LIMIT;
        List<StatusHistoryView> rows = found.stream().limit(StatusHistoryPage.LIMIT).map(this::view).toList();
        return new StatusHistoryPage(rows, truncated);
    }

    private StatusHistoryView view(OrderStatusHistory row) {
        return new StatusHistoryView(row.getOrderId(),
                row.getFromStatus() == null ? "" : row.getFromStatus().name(),
                row.getToStatus().name(),
                row.getActorRole(),
                row.getRecordedAt());
    }
}
