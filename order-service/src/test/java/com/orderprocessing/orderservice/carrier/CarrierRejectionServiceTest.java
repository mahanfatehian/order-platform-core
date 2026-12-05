package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarrierRejectionServiceTest {
    @Mock CarrierRejectionRepository rejections;

    @Test
    void recordingARejectionStoresTheReferenceAndNoPrice() {
        UUID orderId = UUID.randomUUID();
        when(rejections.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CarrierRejection stored = new CarrierRejectionService(rejections).record(orderId, " TRACK-2 ", " closed route ");

        ArgumentCaptor<CarrierRejectionRow> saved = ArgumentCaptor.forClass(CarrierRejectionRow.class);
        verify(rejections).save(saved.capture());
        assertThat(saved.getValue().getOrderId()).isEqualTo(orderId);
        assertThat(saved.getValue().getTrackingReference()).isEqualTo("TRACK-2");
        assertThat(saved.getValue().getReason()).isEqualTo("closed route");
        assertThat(stored.trackingReference()).isEqualTo("TRACK-2");
    }
}
