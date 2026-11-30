package com.orderprocessing.webui.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TaxRateForm {
    public static final int MAX_BPS = 10_000;

    @NotNull
    @Min(0)
    @Max(MAX_BPS)
    private Integer rateBps;

    public Integer getRateBps() {
        return rateBps;
    }

    public void setRateBps(Integer rateBps) {
        this.rateBps = rateBps;
    }

    public boolean accepted() {
        return rateBps != null && rateBps >= 0 && rateBps <= MAX_BPS;
    }
}
