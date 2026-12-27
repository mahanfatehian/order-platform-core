package com.orderprocessing.webui.money;

import com.orderprocessing.webui.dto.WalletEntryView;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerPageTest {
    @Test
    void rowsAreReadAndNotAddedIntoASecondBalance() {
        List<LedgerReading.Line> lines = LedgerPage.lines(List.of(
                entry("CREDIT", 1000), entry("HOLD", 200)));
        assertThat(lines).hasSize(2);
        assertThat(lines.get(0).sentence()).contains("did not add");
        assertThat(lines.get(1).sentence()).contains("Not spent");
    }

    @Test
    void anEmptyLedgerIsEmpty() {
        assertThat(LedgerPage.lines(null)).isEmpty();
    }

    private static WalletEntryView entry(String type, long amount) {
        return new WalletEntryView(UUID.randomUUID(), type, amount, "IRR", "note", "ADMIN", Instant.now());
    }
}
