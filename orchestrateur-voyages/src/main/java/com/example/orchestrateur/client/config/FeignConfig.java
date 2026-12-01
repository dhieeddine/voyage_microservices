package com.example.orchestrateur.client.config;

import feign.RequestInterceptor;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;

public class FeignConfig {

    @Bean
    RequestInterceptor correlationIdInterceptor() {
        return template -> {
            String correlationId = MDC.get("correlationId");
            if (correlationId != null && !correlationId.isBlank()
                    && !template.headers().containsKey("X-Correlation-ID")) {
                template.header("X-Correlation-ID", correlationId);
            }
        };
    }
}
