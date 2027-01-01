package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.OpenHourResponse;
import com.orderprocessing.storeservice.model.OpenHourRecord;
import com.orderprocessing.storeservice.repository.OpenHourRepository;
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
class OpenHourServiceTest {
    @Mock private OpenHourRepository hours;

    private OpenHourService service() {
        return new OpenHourService(hours);
    }

    @Test
    void aPriceWordDoesNotSave() {
        assertThatThrownBy(() -> service().set("8 price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An open hour is not a price");
        verify(hours, never()).save(any());
    }

    @Test
    void theSameHourWritesNothing() {
        when(hours.findById(OpenHourService.ROW_ID)).thenReturn(Optional.of(row(9)));

        OpenHourResponse response = service().set("9");

        assertThat(response.hour()).isEqualTo(9);
        verify(hours, never()).save(any());
    }

    @Test
    void aNewHourIsStored() {
        when(hours.findById(OpenHourService.ROW_ID)).thenReturn(Optional.empty());

        OpenHourResponse response = service().set(" 7 ");

        ArgumentCaptor<OpenHourRecord> saved = ArgumentCaptor.forClass(OpenHourRecord.class);
        verify(hours).save(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(OpenHourService.ROW_ID);
        assertThat(saved.getValue().getHour()).isEqualTo(7);
        assertThat(response.hour()).isEqualTo(7);
    }

    @Test
    void readingDoesNotSave() {
        when(hours.findById(OpenHourService.ROW_ID)).thenReturn(Optional.of(row(10)));

        OpenHourResponse response = service().current();

        assertThat(response.hour()).isEqualTo(10);
        verify(hours, never()).save(any());
    }

    @Test
    void aMissingHourReadsAsUnset() {
        when(hours.findById(OpenHourService.ROW_ID)).thenReturn(Optional.empty());

        OpenHourResponse response = service().current();

        assertThat(response.hour()).isNull();
        assertThat(response.updatedAt()).isNull();
        verify(hours, never()).save(any());
    }

    private static OpenHourRecord row(int hour) {
        OpenHourRecord row = new OpenHourRecord();
        row.setId(OpenHourService.ROW_ID);
        row.setHour(hour);
        row.setUpdatedAt(Instant.parse("2027-01-01T04:00:00Z"));
        return row;
    }
}
