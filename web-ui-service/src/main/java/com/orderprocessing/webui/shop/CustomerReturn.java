package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.ReturnView;

public record CustomerReturn(String status, String orderStatus, String sentence) {
    public static CustomerReturn from(ReturnView row) {
        if (row == null || row.status() == null || row.status().isBlank()) {
            return null;
        }
        String sentence = switch (row.status()) {
            case "REQUESTED" -> "Return requested. The order stays delivered. This page does not refund.";
            case "ACCEPTED" -> "Return accepted. Stock comes back and the capture is refunded once. The order stays delivered.";
            case "REJECTED" -> "Return rejected. Stock and money stay where they are.";
            default -> "This return is recorded. The order status is not changed here.";
        };
        return new CustomerReturn(row.status(), row.orderStatus(), sentence);
    }

    public boolean requested() {
        return "REQUESTED".equals(status);
    }
}
