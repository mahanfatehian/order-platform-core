package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;

import java.util.List;

public final class NextStep {
    private NextStep() {
    }

    public static String first(OrderView order) {
        List<String> steps = FulfillmentChecklist.openSteps(order);
        if (steps.isEmpty()) {
            return "No listed step is open. This is not a launch.";
        }
        return steps.get(0);
    }
}
