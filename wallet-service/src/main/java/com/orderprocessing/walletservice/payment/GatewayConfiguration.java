package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.gateway.iran.IranSandboxGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfiguration {
    @Bean
    public PaymentGateway paymentGateway(@Value("${payment.gateway:iran-sandbox}") String id) {
        if (IranSandboxGateway.ID.equals(id)) {
            return GatewaySelector.select(id, new IranSandboxGateway());
        }
        return GatewaySelector.select(id);
    }
}
