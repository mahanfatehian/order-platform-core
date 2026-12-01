package com.orderprocessing.notificationservice.config;

import com.orderprocessing.notificationservice.mail.MailAdminKeyFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class MailAdminSecurityConfig {

    @Bean
    FilterRegistrationBean<MailAdminKeyFilter> mailAdminKeyFilter(
            @Value("${notification.internal-api-key:}") String apiKey) {
        FilterRegistrationBean<MailAdminKeyFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MailAdminKeyFilter(apiKey));
        registration.addUrlPatterns("/api/admin/mail-sends", "/api/admin/mail-sends/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
