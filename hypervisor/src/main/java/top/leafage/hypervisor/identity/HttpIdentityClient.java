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

package top.leafage.hypervisor.identity;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * HTTP implementation of {@link IdentityClient}.
 * <p>
 * The access token is obtained with the OAuth2 client-credentials grant and is
 * cached by Spring Security until it expires.
 *
 * @author wq li
 */
public class HttpIdentityClient implements IdentityClient {

    public static final String REGISTRATION_ID = "auth-internal";

    private static final Authentication PRINCIPAL =
            new UsernamePasswordAuthenticationToken("hypervisor", null, List.of());
    private static final ParameterizedTypeReference<List<IdentityUser>> USER_LIST =
            new ParameterizedTypeReference<>() {
            };
    private static final ParameterizedTypeReference<List<IdentityNamed>> NAMED_LIST =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public HttpIdentityClient(String baseUrl,
                              OAuth2AuthorizedClientManager authorizedClientManager,
                              OAuth2AuthorizedClientService authorizedClientService) {
        OAuth2ClientHttpRequestInterceptor interceptor =
                new OAuth2ClientHttpRequestInterceptor(authorizedClientManager);
        interceptor.setClientRegistrationIdResolver(request -> REGISTRATION_ID);
        interceptor.setPrincipalResolver(request -> PRINCIPAL);
        interceptor.setAuthorizationFailureHandler(
                OAuth2ClientHttpRequestInterceptor.authorizationFailureHandler(authorizedClientService));

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(2_000);
        requestFactory.setReadTimeout(5_000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .requestInterceptor(interceptor)
                .build();
    }

    @Override
    public List<IdentityUser> usersByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return postUsers("/internal/users/batch", new IdentityQuery(List.copyOf(ids), null, null));
    }

    @Override
    public List<IdentityUser> usersByGroupIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return postUsers("/internal/users/by-groups", IdentityQuery.ofIds(List.copyOf(ids)));
    }

    @Override
    public List<IdentityUser> usersByRoleIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return postUsers("/internal/users/by-roles", IdentityQuery.ofIds(List.copyOf(ids)));
    }

    @Override
    public List<IdentityUser> allUsers() {
        return Optional.ofNullable(restClient.get()
                        .uri("/internal/users/all")
                        .retrieve()
                        .body(USER_LIST))
                .orElse(List.of());
    }

    @Override
    public Map<Long, String> groupNames(Collection<Long> ids) {
        return names("/internal/groups/batch", ids);
    }

    @Override
    public Map<Long, String> roleNames(Collection<Long> ids) {
        return names("/internal/roles/batch", ids);
    }

    private List<IdentityUser> postUsers(String path, IdentityQuery query) {
        return Optional.ofNullable(restClient.post()
                        .uri(path)
                        .body(query)
                        .retrieve()
                        .body(USER_LIST))
                .orElse(List.of());
    }

    private Map<Long, String> names(String path, Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<IdentityNamed> named = Optional.ofNullable(restClient.post()
                        .uri(path)
                        .body(IdentityQuery.ofIds(List.copyOf(ids)))
                        .retrieve()
                        .body(NAMED_LIST))
                .orElse(List.of());
        return named.stream().collect(Collectors.toMap(IdentityNamed::id, IdentityNamed::name));
    }

}
