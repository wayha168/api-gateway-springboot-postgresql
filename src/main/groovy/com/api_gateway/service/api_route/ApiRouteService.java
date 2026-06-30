package com.api_gateway.service.api_route;

import com.api_gateway.dto.RouteRequest;
import com.api_gateway.dto.RouteResponse;
import com.api_gateway.exception.RouteCreateException;
import com.api_gateway.exception.RouteDeleteException;
import com.api_gateway.exception.RouteNotFoundException;
import com.api_gateway.model.ApiRoute;
import com.api_gateway.repository.ApiRouteRepository;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class ApiRouteService implements IApiRouteService {

    private final ApiRouteRepository apiRouteRepository;

    public ApiRouteService(ApiRouteRepository apiRouteRepository) {
        this.apiRouteRepository = apiRouteRepository;
    }

    @Override
    public Mono<RouteResponse> createRoute(RouteRequest request) {
        ApiRoute apiRoute = convertToApiRoute(request);
        return apiRouteRepository.save(apiRoute)
            .doOnSuccess(route -> log.info("Route created successfully: {}", route))
            .map(this::convertToRouteResponse)
            .onErrorMap(error -> {
                log.error("Error creating route: {}", error.getLocalizedMessage(), error);
                return new RouteCreateException("An API Error Occurred");
            });
    }

    @Override
    public Mono<RouteResponse> updateRouteById(Long id, RouteRequest request) {
        return apiRouteRepository.updateRoute(
                id,
                request.uri(),
                request.path(),
                request.method(),
                request.description(),
                request.groupCode(),
                request.status(),
                LocalDateTime.now(),
                "system admin")
            .switchIfEmpty(Mono.error(new RouteNotFoundException("Route not found with id: " + id)))
            .doOnSuccess(route -> log.info("Route updated successfully: {}", route))
            .map(this::convertToRouteResponse);
    }

    @Override
    public Mono<Void> deleteRouteById(Long id) {
        return apiRouteRepository.deleteById(id)
            .doOnSuccess(v -> log.info("Route deleted successfully: id={}", id))
            .onErrorMap(error -> {
                log.error("Error deleting route: {}", error.getLocalizedMessage(), error);
                return new RouteDeleteException("An API Error Occurred");
            });
    }

    @Override
    public Mono<RouteResponse> getRouteById(Long id) {
        return apiRouteRepository.findById(id)
            .switchIfEmpty(Mono.error(new RouteNotFoundException("Route not found with id: " + id)))
            .map(this::convertToRouteResponse);
    }

    @Override
    public Flux<RouteResponse> getAllRoutes() {
        return apiRouteRepository.findAll()
            .map(this::convertToRouteResponse)
            .doOnComplete(() -> log.info("All routes fetched successfully"));
    }

    ApiRoute convertToApiRoute(RouteRequest request) {
        return ApiRoute.builder()
            .uri(request.uri())
            .path(request.path())
            .method(request.method())
            .description(request.description())
            .groupCode(request.groupCode())
            .status(request.status())
            .createdBy("system admin")
            .createdAt(LocalDateTime.now())
            .build();
    }

    RouteResponse convertToRouteResponse(ApiRoute apiRoute) {
        return new RouteResponse(
            apiRoute.getId(),
            apiRoute.getUri(),
            apiRoute.getPath(),
            apiRoute.getMethod(),
            apiRoute.getDescription(),
            apiRoute.getGroupCode(),
            apiRoute.getStatus(),
            apiRoute.getCreatedAt() != null ? apiRoute.getCreatedAt().toString() : null,
            apiRoute.getCreatedBy(),
            apiRoute.getUpdatedAt() != null ? apiRoute.getUpdatedAt().toString() : null,
            apiRoute.getUpdatedBy());
    }
}
