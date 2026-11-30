package com.orderprocessing.walletservice.service;

import com.orderprocessing.walletservice.model.Hold;
import com.orderprocessing.walletservice.model.HoldStatus;
import com.orderprocessing.walletservice.model.Wallet;
import com.orderprocessing.walletservice.repository.HoldRepository;
import com.orderprocessing.walletservice.repository.LedgerEntryRepository;
import com.orderprocessing.walletservice.repository.ProcessedCommandRepository;
import com.orderprocessing.walletservice.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenHoldListTest {
    @Mock WalletRepository wallets;
    @Mock LedgerEntryRepository entries;
    @Mock HoldRepository holds;
    @Mock ProcessedCommandRepository commands;
    @InjectMocks WalletLedger ledger;

    @Test
    void anotherUsersHoldAndAReleasedHoldAreAbsentAndAvailableIsNotReducedAgain() {
        UUID userId = UUID.randomUUID();
        UUID walletId = UUID.randomUUID();
        UUID otherWalletId = UUID.randomUUID();
        Wallet wallet = wallet(walletId, userId);
        Hold ownOpen = hold(walletId, HoldStatus.OPEN, 2_000, Instant.parse("2026-11-02T00:00:00Z"));
        Hold ownReleased = hold(walletId, HoldStatus.RELEASED, 500, Instant.parse("2026-11-03T00:00:00Z"));
        Hold ownCaptured = hold(walletId, HoldStatus.CAPTURED, 700, Instant.parse("2026-11-04T00:00:00Z"));
        Hold foreign = hold(otherWalletId, HoldStatus.OPEN, 9_000, Instant.parse("2026-11-05T00:00:00Z"));
        when(wallets.findByUserId(userId)).thenReturn(Optional.of(wallet));
        when(holds.findByWalletIdAndStatusOrderByCreatedAtDesc(walletId, HoldStatus.OPEN))
                .thenReturn(List.of(ownOpen, ownReleased, ownCaptured, foreign));
        when(entries.booked(walletId)).thenReturn(5_000L);
        when(holds.sumAmountByWalletAndStatus(walletId, HoldStatus.OPEN)).thenReturn(2_000L);

        long before = ledger.available(walletId);
        clearInvocations(entries, holds);
        List<WalletLedger.OpenHold> listed = ledger.openHoldsFor(userId);
        verify(entries, never()).booked(any());
        verify(holds, never()).sumAmountByWalletAndStatus(any(), any());
        verify(holds, never()).save(any());
        verify(entries, never()).save(any());
        long after = ledger.available(walletId);

        assertThat(listed).extracting(WalletLedger.OpenHold::id).containsExactly(ownOpen.getId());
        assertThat(listed).extracting(WalletLedger.OpenHold::amount).containsExactly(2_000L);
        assertThat(listed).extracting(WalletLedger.OpenHold::currency).containsExactly("IRR");
        assertThat(listed).extracting(WalletLedger.OpenHold::orderId).containsExactly(ownOpen.getOrderId());
        assertThat(before).isEqualTo(3_000L);
        assertThat(after).isEqualTo(before);
        assertThat(after).isNotEqualTo(5_000L - 2_000L - 2_000L);
        verify(holds).findByWalletIdAndStatusOrderByCreatedAtDesc(walletId, HoldStatus.OPEN);
        verify(holds, never()).findByWalletIdAndStatusOrderByCreatedAtDesc(otherWalletId, HoldStatus.OPEN);
    }

    @Test
    void aMissingWalletHasNoHoldsAndDoesNotQueryAnotherOwner() {
        UUID userId = UUID.randomUUID();
        when(wallets.findByUserId(userId)).thenReturn(Optional.empty());

        assertThat(ledger.openHoldsFor(userId)).isEmpty();

        verify(holds, never()).findByWalletIdAndStatusOrderByCreatedAtDesc(any(), any());
    }

    private static Wallet wallet(UUID id, UUID userId) {
        Wallet wallet = new Wallet();
        wallet.setId(id);
        wallet.setUserId(userId);
        wallet.setCurrency(Wallet.CURRENCY);
        return wallet;
    }

    private static Hold hold(UUID walletId, HoldStatus status, long amount, Instant createdAt) {
        Hold hold = new Hold();
        hold.setId(UUID.randomUUID());
        hold.setWalletId(walletId);
        hold.setOrderId(UUID.randomUUID());
        hold.setAmount(amount);
        hold.setStatus(status);
        hold.setIdempotencyKey(UUID.randomUUID().toString());
        hold.setCreatedAt(createdAt);
        return hold;
    }
}
