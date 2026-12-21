package com.orderprocessing.orderservice.returns;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReturnSnapshotTest {
    @Test
    void aMissingWindowStaysAtThirtyDays() {
        assertThat(ReturnSnapshot.clean(null)).isEqualTo(30);
        assertThat(ReturnSnapshot.takesReturn(30)).isTrue();
    }

    @Test
    void zeroMeansThisOrderTakesNoReturn() {
        assertThat(ReturnSnapshot.clean(0)).isZero();
        assertThat(ReturnSnapshot.takesReturn(0)).isFalse();
    }

    @Test
    void aWindowOutsideZeroToThirtyIsRefused() {
        assertThatThrownBy(() -> ReturnSnapshot.clean(31)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ReturnSnapshot.clean(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
