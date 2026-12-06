package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.CarrierRejectionPageView;
import com.orderprocessing.webui.dto.CarrierRejectionView;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarrierRejectionMapperTest {
    @Test
    void aRejectionThatNamesAPriceIsLeftOffTheDesk() {
        CarrierRejectionView priced = new CarrierRejectionView(UUID.randomUUID(), "TRACK-1", "price missing", Instant.now());
        CarrierRejectionView clean = new CarrierRejectionView(UUID.randomUUID(), "TRACK-2", "route closed", Instant.now());

        CarrierRejectionDesk desk = CarrierRejectionMapper.toDesk(new CarrierRejectionPageView(List.of(priced, clean), false));

        assertThat(desk.lines()).extracting(CarrierRejectionLine::trackingReference).containsExactly("TRACK-2");
    }
}
