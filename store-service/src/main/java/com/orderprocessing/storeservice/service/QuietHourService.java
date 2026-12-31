package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.QuietHourResponse;
import com.orderprocessing.storeservice.model.QuietHourRecord;
import com.orderprocessing.storeservice.repository.QuietHourRepository;
import com.orderprocessing.storeservice.shop.QuietHour;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Stores the one evening hour after which delivery should not knock. Orders are not written.
 */
@Service
public class QuietHourService {
    static final int ROW_ID = 1;

    private final QuietHourRepository hours;

    public QuietHourService(QuietHourRepository hours) {
        this.hours = hours;
    }

    @Transactional
    public QuietHourResponse set(String hour) {
        int cleaned = QuietHour.clean(hour);
        Optional<QuietHourRecord> existing = hours.findById(ROW_ID);
        if (existing.isPresent() && existing.get().getHour() == cleaned) {
            return toResponse(existing.get());
        }
        QuietHourRecord row = existing.orElseGet(QuietHourRecord::new);
        row.setId(ROW_ID);
        row.setHour(cleaned);
        row.setUpdatedAt(Instant.now());
        hours.save(row);
        return toResponse(row);
    }

    @Transactional(readOnly = true)
    public QuietHourResponse current() {
        return hours.findById(ROW_ID).map(QuietHourService::toResponse).orElseGet(() -> new QuietHourResponse(null, null));
    }

    private static QuietHourResponse toResponse(QuietHourRecord row) {
        return new QuietHourResponse(row.getHour(), row.getUpdatedAt());
    }
}
