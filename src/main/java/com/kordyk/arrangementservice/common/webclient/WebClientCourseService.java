package com.kordyk.arrangementservice.common.webclient;

import com.kordyk.arrangementservice.common.exception.ExternalResourceException;
import com.kordyk.arrangementservice.config.AppPropertiesConfig;
import com.kordyk.arrangementservice.domain.classlesson.dto.CourseResponseDto;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class WebClientCourseService
        implements WebClientService<CourseResponseDto> {
    private final WebClient courseServiceWebClient;
    private final AppPropertiesConfig appPropertiesConfig;

    public WebClientCourseService(
            final WebClient courseServiceWebClient,
            final AppPropertiesConfig appPropertiesConfig) {
        this.courseServiceWebClient = courseServiceWebClient;
        this.appPropertiesConfig = appPropertiesConfig;
    }

    @Override
    @Cacheable(value = "lessonsCache")
    public Flux<CourseResponseDto> fetchList() {
        return courseServiceWebClient
                .get()
                .uri(appPropertiesConfig.courseServiceUrl().fetchCourses())
                .retrieve()
                .bodyToFlux(CourseResponseDto.class)
                .onErrorResume(e -> {
                    throw new ExternalResourceException(null, e.getMessage());
                });
    }

    @Override
    public Mono<CourseResponseDto> fetchById(final String id) {
        return null;
    }

    @Override
    public Flux<CourseResponseDto> fetchListByIds(final List<String> ids) {
        return null;
    }
}
