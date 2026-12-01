package com.example.orchestrateur.client.config;

import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

public final class OAuth2FeignSupport {

    private OAuth2FeignSupport() {
    }

    public static String accessToken(OAuth2AuthorizedClientManager manager, String registrationId) {
        var client = manager.authorize(OAuth2AuthorizeRequest
                .withClientRegistrationId(registrationId)
                .principal("orchestrateur-voyages")
                .build());
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("Impossible d'obtenir le token OAuth2 du client " + registrationId);
        }
        return client.getAccessToken().getTokenValue();
    }
}
