package com.orderprocessing.orderservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShopQuestionTextTest {
    @Test
    void trimsTheFields() {
        assertThat(ShopQuestionText.subject("  Where is my order?  ")).isEqualTo("Where is my order?");
        assertThat(ShopQuestionText.body("  It has not arrived.  ")).isEqualTo("It has not arrived.");
        assertThat(ShopQuestionText.reply("  We are checking.  ")).isEqualTo("We are checking.");
        assertThat(ShopQuestionText.token("  token-1  ")).isEqualTo("token-1");
    }

    @Test
    void emptyFieldsAreRefusedWithTheirMessage() {
        assertThatThrownBy(() -> ShopQuestionText.subject("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A question needs a subject");
        assertThatThrownBy(() -> ShopQuestionText.subject(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A question needs a subject");
        assertThatThrownBy(() -> ShopQuestionText.body(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A question needs a body");
        assertThatThrownBy(() -> ShopQuestionText.reply(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reply needs text");
        assertThatThrownBy(() -> ShopQuestionText.token(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A question needs a client token");
    }

    @Test
    void limitsAreEnforced() {
        assertThat(ShopQuestionText.subject("s".repeat(80))).hasSize(80);
        assertThat(ShopQuestionText.body("b".repeat(1000))).hasSize(1000);
        assertThat(ShopQuestionText.reply("r".repeat(1000))).hasSize(1000);
        assertThat(ShopQuestionText.token("t".repeat(80))).hasSize(80);

        assertThatThrownBy(() -> ShopQuestionText.subject("s".repeat(81)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ShopQuestionText.body("b".repeat(1001)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ShopQuestionText.reply("r".repeat(1001)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ShopQuestionText.token("t".repeat(81)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aQuestionDoesNotAffectMoney() {
        assertThat(ShopQuestionText.affectsMoney()).isFalse();
    }
}
