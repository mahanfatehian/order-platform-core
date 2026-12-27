package com.orderprocessing.webui.money;

import com.orderprocessing.webui.dto.WalletEntryView;

import java.util.List;

/**
 * The rows a customer reads. The available balance stays the wallet's number.
 * This list does not add the rows up into a second balance.
 */
public final class LedgerPage {
    private LedgerPage() {
    }

    public static List<LedgerReading.Line> lines(List<WalletEntryView> entries) {
        if (entries == null || entries.isEmpty()) {
            return List.of();
        }
        return entries.stream().map(entry -> LedgerReading.of(entry.type(), entry.amount())).toList();
    }
}
