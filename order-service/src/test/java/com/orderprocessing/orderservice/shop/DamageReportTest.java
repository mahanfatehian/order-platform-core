package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DamageReportTest {
    @Test
    void aReasonIsFolded() {
        assertThat(DamageReport.clean("  Corner\r\ncrushed  ")).isEqualTo("Corner crushed");
    }

    @Test
    void anEmptyOrLongReasonIsRefused() {
        assertThatThrownBy(() -> DamageReport.clean(" \t "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A damage report needs a reason");
        assertThat(DamageReport.clean("a".repeat(180))).hasSize(180);
        assertThatThrownBy(() -> DamageReport.clean("a".repeat(181)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A damage report is at most 180 characters");
    }

    @Test
    void aCardNumberIsRefusedAndAPhoneIsKept() {
        assertThatThrownBy(() -> DamageReport.clean("box 4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A damage report cannot store a card number");
        assertThat(DamageReport.clean("Call 09123456789 about the dent")).isEqualTo("Call 09123456789 about the dent");
    }

    @Test
    void onlyADeliveredOrderCanBeReported() {
        assertThat(DamageReport.canReport(Order.Status.DELIVERED)).isTrue();
        assertThat(DamageReport.canReport(Order.Status.SHIPPED)).isFalse();
        assertThat(DamageReport.canReport(Order.Status.PACKAGED)).isFalse();
        assertThat(DamageReport.canReport(Order.Status.CONFIRMED)).isFalse();
        assertThat(DamageReport.canReport(Order.Status.CANCELLED)).isFalse();
        assertThat(DamageReport.canReport(Order.Status.FAILED)).isFalse();
        assertThat(DamageReport.canReport(Order.Status.PENDING)).isFalse();
        assertThat(DamageReport.canReport(null)).isFalse();
    }

    @Test
    void reportingDoesNotRefundOrChangeStatus() {
        assertThat(DamageReport.refunds()).isFalse();
        assertThat(DamageReport.changesStatus()).isFalse();
    }
}
