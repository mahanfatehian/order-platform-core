package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShopWindowRequest;
import com.orderprocessing.storeservice.dto.ShopWindowResponse;
import com.orderprocessing.storeservice.exception.RankingClaimException;
import com.orderprocessing.storeservice.model.ShopWindow;
import com.orderprocessing.storeservice.repository.ShopClosureRepository;
import com.orderprocessing.storeservice.repository.ShopWindowRepository;
import com.orderprocessing.storeservice.shop.LineCap;
import com.orderprocessing.storeservice.shop.OrderMinimum;
import com.orderprocessing.storeservice.shop.RankingClaim;
import com.orderprocessing.storeservice.shop.ReturnDays;
import com.orderprocessing.storeservice.shop.ShopHours;
import com.orderprocessing.storeservice.shop.SupportEmail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class ShopWindowService {
    private final ShopWindowRepository windows;
    private ShopClosureRepository closures;

    public ShopWindowService(ShopWindowRepository windows) {
        this.windows = windows;
    }

    @Autowired(required = false)
    public void setClosures(ShopClosureRepository closures) {
        this.closures = closures;
    }

    @Transactional(readOnly = true)
    public ShopWindowResponse read() {
        return windows.findById(ShopWindow.SINGLETON_ID)
                .map(this::toResponse)
                .orElseGet(() -> new ShopWindowResponse("Shop", "", "", ShopHours.EVERY_DAY, 30, 0, 0,
                        closedDates()));
    }

    @Transactional
    public ShopWindowResponse replace(ShopWindowRequest request) {
        String name = request.displayName().trim();
        String notice = request.notice() == null ? "" : request.notice().trim();
        String email = SupportEmail.clean(request.supportEmail());
        String days = ShopHours.clean(request.openDays());
        int returnDays = ReturnDays.clean(request.returnDays());
        if (RankingClaim.claimsRanking(name) || RankingClaim.claimsRanking(notice) || RankingClaim.claimsRanking(email)
                || RankingClaim.claimsRanking(days)) {
            throw new RankingClaimException();
        }
        ShopWindow window = windows.findById(ShopWindow.SINGLETON_ID).orElseGet(ShopWindow::new);
        window.setId(ShopWindow.SINGLETON_ID);
        window.setDisplayName(name);
        window.setNotice(notice);
        window.setSupportEmail(email);
        window.setOpenDays(days);
        window.setReturnDays(returnDays);
        window.setMinOrderRials(request.minOrderRials() == null
                ? window.getMinOrderRials() : OrderMinimum.clean(request.minOrderRials()));
        window.setMaxUnits(request.maxUnits() == null
                ? window.getMaxUnits() : LineCap.clean(request.maxUnits()));
        window.setUpdatedAt(Instant.now());
        return toResponse(windows.save(window));
    }

    private ShopWindowResponse toResponse(ShopWindow window) {
        return new ShopWindowResponse(window.getDisplayName(), window.getNotice(),
                window.getSupportEmail() == null ? "" : window.getSupportEmail(),
                window.getOpenDays() == null ? ShopHours.EVERY_DAY : window.getOpenDays(),
                window.getReturnDays(), window.getMinOrderRials(), window.getMaxUnits(), closedDates());
    }

    private List<LocalDate> closedDates() {
        return closures == null ? List.of() : closures.findAllByOrderByClosedOnAsc().stream()
                .map(row -> row.getClosedOn()).toList();
    }
}
