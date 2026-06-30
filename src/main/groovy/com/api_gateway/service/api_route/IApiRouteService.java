package com.api_gateway.service.api_route;

import com.api_gateway.dto.RouteRequest;
import com.api_gateway.dto.RouteResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IApiRouteService {

    Mono<RouteResponse> createRoute(RouteRequest request);

    Mono<RouteResponse> getRouteById(Long id);

    Flux<RouteResponse> getAllRoutes();

    Mono<RouteResponse> updateRouteById(Long id, RouteRequest request);

    Mono<Void> deleteRouteById(Long id);
}
