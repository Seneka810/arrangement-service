package com.kordyk.arrangementservice.common.webclient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.member.dto.UserProfileResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Service
public class WebClientUserProfileService
        implements WebClientService<UserProfileResponseDto> {
    private final WebClient userProfileWebClient;
    private final AppPropertiesConfig appPropertiesConfig;

    public WebClientUserProfileService(
            final WebClient userProfileWebClient,
            final AppPropertiesConfig appPropertiesConfig) {
        this.userProfileWebClient = userProfileWebClient;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    public Flux<UserProfileResponseDto> fetchList() {
        return null;
    }

    @Override
    public Mono<UserProfileResponseDto> fetchById(final String id) {
        return userProfileWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(appPropertiesConfig.userProfileServiceUrl()
                                .fetchUser())
                        .build(id))
                .retrieve()
                .bodyToMono(UserProfileResponseDto.class)
                .onErrorResume(e -> {
                    throw new ExternalResourceException(
                            UUID.fromString(id), e.getMessage());
                });
    }

    @Override
    public Flux<UserProfileResponseDto> fetchListByIds(final List<String> ids) {
        return userProfileWebClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path(appPropertiesConfig.userProfileServiceUrl()
                                .fetchUsersList())
                        .queryParam("ids", String.join(",", ids))
                        .build())
                .retrieve()
                .bodyToFlux(UserProfileResponseDto.class)
                .onErrorResume(e -> {
                    throw new ExternalResourceException(
                            null, appPropertiesConfig
                                          .exception().coursesNotFound()
                                  + ids + "\n" + e.getMessage());
                });
    }
}
