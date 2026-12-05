package com.orderprocessing.orderservice.carrier;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class CarrierRejectionService {
    private final CarrierRejectionRepository rejections;

    public CarrierRejectionService(CarrierRejectionRepository rejections) {
        this.rejections = rejections;
    }

    @Transactional
    public CarrierRejection record(UUID orderId, String trackingReference, String reason) {
        CarrierRejection rejection = new CarrierRejection(orderId, trackingReference, reason, Instant.now());
        return rejections.save(CarrierRejectionRow.from(rejection)).toRejection();
    }

    @Transactional(readOnly = true)
    public CarrierRejectionPage latest() {
        var rows = rejections.findAllByOrderByRejectedAtDescIdDesc(PageRequest.of(0, CarrierRejectionPage.LIMIT + 1));
        boolean truncated = rows.size() > CarrierRejectionPage.LIMIT;
        var page = rows.stream().limit(CarrierRejectionPage.LIMIT).map(CarrierRejectionRow::toRejection).toList();
        return new CarrierRejectionPage(page, truncated);
    }
}
