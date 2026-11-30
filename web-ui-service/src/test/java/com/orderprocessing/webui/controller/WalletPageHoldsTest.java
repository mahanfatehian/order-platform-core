package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OpenHoldView;
import com.orderprocessing.webui.dto.WalletBalanceView;
import com.orderprocessing.webui.money.WalletDesk;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletPageHoldsTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks WalletPageController controller;

    @Test
    void listingHoldsDoesNotSpendThemAgain() {
        UUID userId = UUID.randomUUID();
        WalletBalanceView balance = new WalletBalanceView(userId, "IRR", 5_000, 3_000, 2_000);
        OpenHoldView open = new OpenHoldView(UUID.randomUUID(), 2_000, "IRR", UUID.randomUUID(),
                Instant.parse("2026-11-02T00:00:00Z"));
        when(client.myWalletBalance()).thenReturn(balance);
        when(client.myWalletEntries()).thenReturn(List.of());
        when(client.myOpenHolds()).thenReturn(List.of(open));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.ledger(model)).isEqualTo("wallet/index");

        WalletDesk desk = (WalletDesk) model.get("desk");
        assertThat(desk.available()).isEqualTo(3_000);
        assertThat(desk.available()).isNotEqualTo(3_000 - open.amount());
        assertThat(desk.holds()).containsExactly(open);
        assertThat(desk.holds()).allSatisfy(hold -> {
            assertThat(hold.label()).isEqualTo("Unavailable, not spent");
            assertThat(hold.spent()).isFalse();
            assertThat(hold.amount()).isEqualTo(2_000);
            assertThat(hold.currency()).isEqualTo("IRR");
        });
        verify(client, never()).creditWallet(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void aMissingWalletDoesNotListHolds() {
        when(client.myWalletBalance()).thenReturn(null);
        ExtendedModelMap model = new ExtendedModelMap();

        controller.ledger(model);

        assertThat(model.get("desk")).isNull();
        verify(client, never()).myOpenHolds();
    }
}
