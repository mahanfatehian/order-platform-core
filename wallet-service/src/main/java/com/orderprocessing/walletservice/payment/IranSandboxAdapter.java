package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayAdapter;
import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.gateway.iran.IranSandboxGateway;
import org.springframework.stereotype.Component;

/**
 * The Iran-shaped sandbox. A company adapter is another {@link GatewayAdapter} with its own id.
 */
@Component
public class IranSandboxAdapter implements GatewayAdapter {
    private final IranSandboxGateway gateway = new IranSandboxGateway();

    @Override
    public PaymentGateway gateway() {
        return gateway;
    }
}
