package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayAdapter;
import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.gateway.iran.IranCompanyGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The Iran company profile. It charges nothing until {@code payment.iran.merchant-id} is set
 * and {@code payment.gateway} is {@code iran-company}.
 */
@Component
public class IranCompanyAdapter implements GatewayAdapter {
    private final IranCompanyGateway gateway;

    public IranCompanyAdapter(@Value("${payment.iran.merchant-id:}") String merchantId) {
        this.gateway = new IranCompanyGateway(merchantId);
    }

    @Override
    public PaymentGateway gateway() {
        return gateway;
    }
}
