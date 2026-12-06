package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.MailKindCountView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MailKindMapperTest {
    @Test
    void aMissingKindStaysZeroAndTheBodyIsNotKept() {
        MailKindDesk desk = MailKindMapper.toDesk(List.of(new MailKindCountView("CONFIRMED", 2, 1)));

        assertThat(desk.lines()).hasSize(5);
        assertThat(desk.lines().getFirst().sent()).isEqualTo(2);
        assertThat(desk.lines().get(4).total()).isZero();
    }
}
