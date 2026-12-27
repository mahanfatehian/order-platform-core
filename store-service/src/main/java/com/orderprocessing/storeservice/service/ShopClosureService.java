package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.model.ShopClosure;
import com.orderprocessing.storeservice.repository.ShopClosureRepository;
import com.orderprocessing.storeservice.shop.ClosureDay;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Stores dates the shop takes no orders. Adding or removing a closure never calls the wallet or changes an order.
 */
@Service
public class ShopClosureService {
    private final ShopClosureRepository closures;

    public ShopClosureService(ShopClosureRepository closures) {
        this.closures = closures;
    }

    @Transactional
    public ShopClosure add(LocalDate date, String reason) {
        LocalDate closedOn = ClosureDay.requireDate(date);
        String cleaned = ClosureDay.cleanReason(reason);
        java.util.Optional<ShopClosure> existing = closures.findById(closedOn);
        if (existing.isPresent()) {
            return existing.get();
        }
        ShopClosure closure = new ShopClosure();
        closure.setClosedOn(closedOn);
        closure.setReason(cleaned);
        closure.setCreatedAt(Instant.now());
        return closures.save(closure);
    }

    @Transactional
    public void remove(LocalDate date) {
        if (date == null) {
            return;
        }
        closures.findById(date).ifPresent(closures::delete);
    }

    @Transactional(readOnly = true)
    public List<ShopClosure> list() {
        return closures.findAllByOrderByClosedOnAsc();
    }

    @Transactional(readOnly = true)
    public Set<LocalDate> dates() {
        return list().stream().map(ShopClosure::getClosedOn).collect(Collectors.toUnmodifiableSet());
    }
}
