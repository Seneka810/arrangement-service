package com.kordyk.arrangementservice.common.webclient;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface WebClientService<T> {
    Flux<T> fetchList();

    Mono<T> fetchById(String id);

    Flux<T> fetchListByIds(List<String> ids);
}
