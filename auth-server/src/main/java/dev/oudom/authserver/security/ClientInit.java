package dev.oudom.authserver.security;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ClientInit {

    private final RegisteredClientRepository registeredClientRepository;

    @PostConstruct
    public void initClients() {


        // Client 1: Authorization Code + PKCE
        if (registeredClientRepository.findByClientId("pkce-client") == null) {

            RegisteredClient pkceClient = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("pkce-client")
                    .clientName("PKCE Demo Client")
                    .clientIdIssuedAt(Instant.now())

                    // For Postman testing (confidential client with secret)
                    .clientSecret("{noop}pkce-secret")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

                    // OAuth2 flows
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)

                    // Postman callback
                    .redirectUri("https://oauth.pstmn.io/v1/callback")

                    // Scopes
                    .scope("read")

                    // Enforce PKCE
                    .clientSettings(ClientSettings.builder()
                            .requireProofKey(true)
                            .requireAuthorizationConsent(true)
                            .build())

                    // Token rules
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofMinutes(30))     // 30 minutes
                            .refreshTokenTimeToLive(Duration.ofDays(3))         // 3 days
                            .reuseRefreshTokens(false)                           // one-time use
                            .build())

                    .build();

            registeredClientRepository.save(pkceClient);
            log.info("PKCE client created");
        }

        // Client 2: Client Credentials
        if (registeredClientRepository.findByClientId("service-client") == null) {

            RegisteredClient serviceClient = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("service-client")
                    .clientName("Service Client")
                    .clientIdIssuedAt(Instant.now())

                    // Confidential client
                    .clientSecret("{noop}service-secret")
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)

                    // OAuth2 flow
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)

                    // Scopes
                    .scope("read")

                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofMinutes(30))
                            .build())

                    .build();

            registeredClientRepository.save(serviceClient);
            log.info("Client credentials client created");
        }
    }
}
