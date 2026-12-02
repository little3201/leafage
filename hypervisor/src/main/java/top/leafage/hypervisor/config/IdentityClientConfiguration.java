/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.leafage.hypervisor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ClientCredentialsOAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.RestClientClientCredentialsTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import top.leafage.hypervisor.identity.HttpIdentityClient;
import top.leafage.hypervisor.identity.IdentityClient;

/**
 * Identity client configuration, authenticated with the OAuth2 client-credentials grant.
 *
 * @author wq li
 */
@Configuration(proxyBeanMethods = false)
public class IdentityClientConfiguration {

    @Bean
    public IdentityClient identityClient(@Value("${app.identity.base-url}") String baseUrl,
                                         @Value("${app.identity.client-id:internal-client}") String clientId,
                                         @Value("${app.identity.client-secret}") String clientSecret,
                                         @Value("${app.identity.scope:identity.read}") String scope,
                                         @Value("${app.identity.token-uri:}") String tokenUri) {
        String resolvedTokenUri = StringUtils.hasText(tokenUri) ? tokenUri : baseUrl + "/oauth2/token";

        ClientRegistration registration = ClientRegistration
                .withRegistrationId(HttpIdentityClient.REGISTRATION_ID)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .tokenUri(resolvedTokenUri)
                .scope(scope)
                .clientName("auth-internal")
                .build();

        ClientRegistrationRepository registrationRepository =
                new InMemoryClientRegistrationRepository(registration);
        OAuth2AuthorizedClientService authorizedClientService =
                new InMemoryOAuth2AuthorizedClientService(registrationRepository);

        AuthorizedClientServiceOAuth2AuthorizedClientManager authorizedClientManager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrationRepository,
                        authorizedClientService);

        RestClientClientCredentialsTokenResponseClient tokenResponseClient =
                new RestClientClientCredentialsTokenResponseClient();
        tokenResponseClient.setRestClient(RestClient.builder()
                .requestFactory(timeoutRequestFactory())
                .build());
        ClientCredentialsOAuth2AuthorizedClientProvider clientCredentialsProvider =
                new ClientCredentialsOAuth2AuthorizedClientProvider();
        clientCredentialsProvider.setAccessTokenResponseClient(tokenResponseClient);
        authorizedClientManager.setAuthorizedClientProvider(clientCredentialsProvider);

        return new HttpIdentityClient(baseUrl, authorizedClientManager, authorizedClientService);
    }

    private static SimpleClientHttpRequestFactory timeoutRequestFactory() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(2_000);
        requestFactory.setReadTimeout(5_000);
        return requestFactory;
    }

}
