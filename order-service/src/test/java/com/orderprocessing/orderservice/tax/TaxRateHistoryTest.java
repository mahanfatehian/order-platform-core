package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxRateHistoryTest {
    @Mock TaxRateRepository rates;
    @Mock TaxRateChangeRepository changes;

    @Test
    void aRealChangeAppendsOneRowAndDoesNotEditThePreviousRate() {
        TaxRateService service = new TaxRateService(rates, changes);
        UUID actor = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");
        when(rates.findById(TaxTable.COUNTRY)).thenReturn(Optional.empty());
        when(rates.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(changes.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.setIranRate(1000, actor).rateBps()).isEqualTo(1000);

        ArgumentCaptor<TaxRateChange> saved = ArgumentCaptor.forClass(TaxRateChange.class);
        verify(changes).save(saved.capture());
        assertThat(saved.getValue().getCountry()).isEqualTo("IR");
        assertThat(saved.getValue().getPreviousBps()).isZero();
        assertThat(saved.getValue().getNextBps()).isEqualTo(1000);
        assertThat(saved.getValue().getActorUserId()).isEqualTo(actor);
        assertThat(saved.getValue().getId()).isNotNull();
    }

    @Test
    void savingTheSameRateWritesNoHistory() {
        TaxRateService service = new TaxRateService(rates, changes);
        TaxRate current = new TaxRate();
        current.setCountry("IR");
        current.setRateBps(1000);
        when(rates.findById(TaxTable.COUNTRY)).thenReturn(Optional.of(current));

        assertThat(service.setIranRate(1000).rateBps()).isEqualTo(1000);

        verify(rates, never()).save(any());
        verify(changes, never()).save(any());
    }

    @Test
    void historyIsNewestFirstAndDoesNotSaveTheCurrentRate() {
        TaxRateService service = new TaxRateService(rates, changes);
        TaxRateChange newer = change(1000, 2500, Instant.parse("2026-11-02T10:00:00Z"));
        TaxRateChange older = change(0, 1000, Instant.parse("2026-11-01T10:00:00Z"));
        when(changes.findByCountryOrderByChangedAtDescIdDesc("IR")).thenReturn(List.of(newer, older));

        List<TaxRateChangeView> history = service.history();

        assertThat(history).extracting(TaxRateChangeView::previousBps).containsExactly(1000, 0);
        assertThat(history).extracting(TaxRateChangeView::nextBps).containsExactly(2500, 1000);
        verify(rates, never()).save(any());
        verify(changes, never()).save(any());
    }

    @Test
    void anOutOfRangeRateWritesNoHistory() {
        TaxRateService service = new TaxRateService(rates, changes);

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.setIranRate(10_001))
                .isInstanceOf(IllegalArgumentException.class);

        verify(rates, never()).save(any());
        verify(changes, never()).save(any());
    }

    private TaxRateChange change(int previous, int next, Instant when) {
        TaxRateChange row = new TaxRateChange();
        row.setId(UUID.randomUUID());
        row.setCountry("IR");
        row.setPreviousBps(previous);
        row.setNextBps(next);
        row.setChangedAt(when);
        return row;
    }
}
