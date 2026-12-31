package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.QuietHourResponse;
import com.orderprocessing.storeservice.model.QuietHourRecord;
import com.orderprocessing.storeservice.repository.QuietHourRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuietHourServiceTest {
    @Mock private QuietHourRepository hours;

    private QuietHourService service() {
        return new QuietHourService(hours);
    }

    @Test
    void aPriceWordDoesNotSave() {
        assertThatThrownBy(() -> service().set("18 price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A quiet hour is not a price");
        verify(hours, never()).save(any());
    }

    @Test
    void theSameHourWritesNothing() {
        when(hours.findById(QuietHourService.ROW_ID)).thenReturn(Optional.of(row(18)));

        QuietHourResponse response = service().set("18");

        assertThat(response.hour()).isEqualTo(18);
        verify(hours, never()).save(any());
    }

    @Test
    void aNewHourIsStored() {
        when(hours.findById(QuietHourService.ROW_ID)).thenReturn(Optional.empty());

        QuietHourResponse response = service().set(" 20 ");

        ArgumentCaptor<QuietHourRecord> saved = ArgumentCaptor.forClass(QuietHourRecord.class);
        verify(hours).save(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(QuietHourService.ROW_ID);
        assertThat(saved.getValue().getHour()).isEqualTo(20);
        assertThat(response.hour()).isEqualTo(20);
    }

    @Test
    void readingDoesNotSave() {
        when(hours.findById(QuietHourService.ROW_ID)).thenReturn(Optional.of(row(19)));

        QuietHourResponse response = service().current();

        assertThat(response.hour()).isEqualTo(19);
        verify(hours, never()).save(any());
    }

    @Test
    void aMissingHourReadsAsUnset() {
        when(hours.findById(QuietHourService.ROW_ID)).thenReturn(Optional.empty());

        QuietHourResponse response = service().current();

        assertThat(response.hour()).isNull();
        assertThat(response.updatedAt()).isNull();
        verify(hours, never()).save(any());
    }

    private static QuietHourRecord row(int hour) {
        QuietHourRecord row = new QuietHourRecord();
        row.setId(QuietHourService.ROW_ID);
        row.setHour(hour);
        row.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
