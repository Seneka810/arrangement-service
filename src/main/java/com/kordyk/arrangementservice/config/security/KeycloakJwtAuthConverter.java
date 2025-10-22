package com.kordyk.arrangementservice.config.security;

import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class KeycloakJwtAuthConverter implements
        Converter<Jwt, AbstractAuthenticationToken> {
    private final AppPropertiesConfig appPropertiesConfig;

    public KeycloakJwtAuthConverter(
            final AppPropertiesConfig appPropertiesConfig) {
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    public AbstractAuthenticationToken convert(@NonNull final Jwt source) {
        Collection<? extends GrantedAuthority> jwtAuthorities =
                new JwtGrantedAuthoritiesConverter().convert(source);

        return new JwtAuthenticationToken(
                source,
                Stream.concat(
                        jwtAuthorities.stream(),
                        extractResourcesRoles(source).stream()
                ).collect(Collectors.toSet())
        );
    }

    private Collection<? extends GrantedAuthority> extractResourcesRoles(
            final Jwt jwt) {
        var resourceAccess = new HashMap<>(
                jwt.getClaim(appPropertiesConfig.jwt().resourceAccessLabel()));
        var accountRoles = (Map<String, List<String>>) resourceAccess.get(
                appPropertiesConfig.service().name());
        List<String> roles =
                accountRoles.get(appPropertiesConfig.jwt().rolesLabel());
        return roles
                .stream()
                .map(role -> new SimpleGrantedAuthority(
                        "ROLE_" + role.replace("-", "_")))
                .collect(Collectors.toSet());
    }
}
