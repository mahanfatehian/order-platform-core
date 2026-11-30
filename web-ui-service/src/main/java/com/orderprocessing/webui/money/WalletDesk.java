package com.orderprocessing.webui.money;

import com.orderprocessing.webui.dto.OpenHoldView;
import com.orderprocessing.webui.dto.WalletBalanceView;

import java.util.List;

public record WalletDesk(long available, long openHolds, String currency, List<OpenHoldView> holds) {
    public WalletDesk {
        holds = holds == null ? List.of() : List.copyOf(holds);
    }

    public static WalletDesk of(WalletBalanceView balance, List<OpenHoldView> holds) {
        List<OpenHoldView> rows = holds == null ? List.of() : List.copyOf(holds);
        return new WalletDesk(balance.available(), balance.openHolds(), balance.currency(), rows);
    }

    public long listedAmount() {
        return holds.stream().mapToLong(OpenHoldView::amount).sum();
    }
}
