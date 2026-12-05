package com.orderprocessing.orderservice.carrier;

public record CarrierRejectionNote(String text) {
    public static final String TEXT = "A rejection keeps the reference and the reason. It has no rate and no price.";

    public CarrierRejectionNote {
        if (!TEXT.equals(text)) {
            throw new IllegalArgumentException("The carrier rejection note is fixed");
        }
    }

    public static CarrierRejectionNote standard() {
        return new CarrierRejectionNote(TEXT);
    }
}
