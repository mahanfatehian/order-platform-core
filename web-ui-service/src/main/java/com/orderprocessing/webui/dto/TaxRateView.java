package com.orderprocessing.webui.dto;

public record TaxRateView(String country, int rateBps) {
    public TaxRateView {
        country = country == null || country.isBlank() ? "IR" : country;
    }
}
