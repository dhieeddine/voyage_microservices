package com.example.orchestrateur.client.config;

import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

public class VolsFeignConfig {

    @Bean
    @ConditionalOnProperty(name = "app.security.jwt.enabled", havingValue = "true")
    RequestInterceptor volsOAuth2Interceptor(OAuth2AuthorizedClientManager manager) {
        return template -> template.header("Authorization",
                "Bearer " + OAuth2FeignSupport.accessToken(manager, "vols"));
    }
}
