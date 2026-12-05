package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CarrierRejectionControllerTest {
    @Test
    void theReadReturnsThePageAndDoesNotRecordARejection() {
        CarrierRejectionService rejections = mock(CarrierRejectionService.class);
        CarrierRejectionPage page = new CarrierRejectionPage(List.of(
                new CarrierRejection(UUID.randomUUID(), "TRACK-1", "closed", Instant.now())), false);
        when(rejections.latest()).thenReturn(page);

        assertThat(new CarrierRejectionController(rejections).latest()).isSameAs(page);
        verify(rejections).latest();
        verify(rejections, never()).record(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any());
    }
}
