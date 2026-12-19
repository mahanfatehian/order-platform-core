package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShopWindowRequest;
import com.orderprocessing.storeservice.dto.ShopWindowResponse;
import com.orderprocessing.storeservice.exception.RankingClaimException;
import com.orderprocessing.storeservice.model.ShopWindow;
import com.orderprocessing.storeservice.repository.ShopWindowRepository;
import com.orderprocessing.storeservice.shop.RankingClaim;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ShopWindowService {
    private final ShopWindowRepository windows;

    public ShopWindowService(ShopWindowRepository windows) {
        this.windows = windows;
    }

    @Transactional(readOnly = true)
    public ShopWindowResponse read() {
        return windows.findById(ShopWindow.SINGLETON_ID)
                .map(this::toResponse)
                .orElseGet(() -> new ShopWindowResponse("Shop", ""));
    }

    @Transactional
    public ShopWindowResponse replace(ShopWindowRequest request) {
        String name = request.displayName().trim();
        String notice = request.notice() == null ? "" : request.notice().trim();
        if (RankingClaim.claimsRanking(name) || RankingClaim.claimsRanking(notice)) {
            throw new RankingClaimException();
        }
        ShopWindow window = windows.findById(ShopWindow.SINGLETON_ID).orElseGet(ShopWindow::new);
        window.setId(ShopWindow.SINGLETON_ID);
        window.setDisplayName(name);
        window.setNotice(notice);
        window.setUpdatedAt(Instant.now());
        return toResponse(windows.save(window));
    }

    private ShopWindowResponse toResponse(ShopWindow window) {
        return new ShopWindowResponse(window.getDisplayName(), window.getNotice());
    }
}
