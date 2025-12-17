package com.facenet.wms.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakConfig {

    @Value("${keycloak_mdm.baseUrl}")
    private String keycloakBaseUrl;
    @Value("${keycloak_aps.baseUrl}")
    private String keycloakBaseUrlAps;

    @Value("${keycloak.auth-server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realmAdmin;

    @Value("${keycloak.resource}")
    private String clientIdAdmin;

    @Value("${keycloak.credentials.username}")
    private String usernameAdmin;

    @Value("${keycloak.credentials.password}")
    private String passwordAdmin;

    @Value("${keycloak_mdm.realm}")
    private String realm;

    @Value("${keycloak_mdm.clientId}")
    private String clientId;

    @Value("${keycloak_mdm.clientSecret}")
    private String clientSecret;

    @Value("${keycloak_mdm.username}")
    private String username;

    @Value("${keycloak_mdm.password}")
    private String password;

    @Value("${keycloak_qms.clientId}")
    private String clientIdQms;

    @Value("${keycloak_qms.clientSecret}")
    private String clientSecretQms;

    @Value("${keycloak_qms.username}")
    private String usernameQms;

    @Value("${keycloak_qms.password}")
    private String passwordQms;

    @Value("${keycloak_aps.realm}")
    private String realmAps;

    @Value("${keycloak_aps.clientId}")
    private String clientIdAps;

    @Value("${keycloak_aps.clientSecret}")
    private String clientSecretAps;

    @Value("${keycloak_aps.username}")
    private String usernameAps;

    @Value("${keycloak_aps.password}")
    private String passwordAps;

    @Bean
    public Keycloak getKeycloak() {
        return KeycloakBuilder
            .builder()
            .grantType(OAuth2Constants.PASSWORD)
            .serverUrl(serverUrl)
            .realm(realmAdmin)
            .clientId(clientIdAdmin)
            .username(usernameAdmin)
            .password(passwordAdmin)
            .build();
    }

    @Bean
    public MdmConfigure tokenProvider() {
        return new MdmConfigure(keycloakBaseUrl, realm, clientId, clientSecret, username, password);
    }

    @Bean
    public ApsConfigure ApstokenProvider() {
        return new ApsConfigure(keycloakBaseUrlAps, realmAps, clientIdAps, clientSecretAps, usernameAps, passwordAps);
    }

    @Bean
    public QmsConfigure QmstokenProvider() {
        return new QmsConfigure(keycloakBaseUrl, realm, clientIdQms, clientSecretQms, usernameQms, passwordQms);
    }
}
