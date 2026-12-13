package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayAdapter;
import com.orderprocessing.gateway.PaymentGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class GatewayConfiguration {
    @Bean
    public PaymentGateway paymentGateway(@Value("${payment.gateway:iran-sandbox}") String id,
                                         List<GatewayAdapter> adapters) {
        PaymentGateway[] gateways = adapters.stream().map(GatewayAdapter::gateway).toArray(PaymentGateway[]::new);
        return GatewaySelector.select(id, gateways);
    }
}
