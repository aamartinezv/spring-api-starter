package com.codewithmosh.store.users;

import com.codewithmosh.store.common.SecurityRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class UserSecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.requestMatchers(HttpMethod.GET, "/users").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, "/users/{id}").hasRole(Role.ADMIN.name())
                .requestMatchers(HttpMethod.POST, "/users").permitAll()

                // 4. Any authenticated user can access these (Ownership checked later via @PostAuthorize)
                .requestMatchers(HttpMethod.GET, "/users/{id}").authenticated()
                .requestMatchers(HttpMethod.PUT, "/users/{id}").authenticated()
                .requestMatchers(HttpMethod.POST, "/users/{id}/change-password").authenticated();
    }
}