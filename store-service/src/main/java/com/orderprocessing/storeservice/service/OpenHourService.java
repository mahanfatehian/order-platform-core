package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.OpenHourResponse;
import com.orderprocessing.storeservice.model.OpenHourRecord;
import com.orderprocessing.storeservice.repository.OpenHourRepository;
import com.orderprocessing.storeservice.shop.OpenHour;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Stores the one morning hour when packing may start. Orders are not written.
 */
@Service
public class OpenHourService {
    static final int ROW_ID = 1;

    private final OpenHourRepository hours;

    public OpenHourService(OpenHourRepository hours) {
        this.hours = hours;
    }

    @Transactional
    public OpenHourResponse set(String hour) {
        int cleaned = OpenHour.clean(hour);
        Optional<OpenHourRecord> existing = hours.findById(ROW_ID);
        if (existing.isPresent() && existing.get().getHour() == cleaned) {
            return toResponse(existing.get());
        }
        OpenHourRecord row = existing.orElseGet(OpenHourRecord::new);
        row.setId(ROW_ID);
        row.setHour(cleaned);
        row.setUpdatedAt(Instant.now());
        hours.save(row);
        return toResponse(row);
    }

    @Transactional(readOnly = true)
    public OpenHourResponse current() {
        return hours.findById(ROW_ID).map(OpenHourService::toResponse).orElseGet(() -> new OpenHourResponse(null, null));
    }

    private static OpenHourResponse toResponse(OpenHourRecord row) {
        return new OpenHourResponse(row.getHour(), row.getUpdatedAt());
    }
}
