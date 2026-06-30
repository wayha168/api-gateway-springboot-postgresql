package com.api_gateway.controller;

import com.api_gateway.dto.RouteRequest;
import com.api_gateway.dto.RouteResponse;
import com.api_gateway.exception.ApiResponse;
import com.api_gateway.exception.RouteCreateException;
import com.api_gateway.exception.RouteDeleteException;
import com.api_gateway.exception.RouteNotFoundException;
import com.api_gateway.service.api_route.IApiRouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/api-routes", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class ApiRouteRestController {

    private final IApiRouteService apiRouteService;

    public ApiRouteRestController(IApiRouteService apiRouteService) {
        this.apiRouteService = apiRouteService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ApiResponse<RouteResponse>> createRoute(@RequestBody RouteRequest request) {
        log.info("Creating route: {}", request);

        return apiRouteService.createRoute(request)
            .map(ApiResponse::success)
            .onErrorResume(RouteCreateException.class, error -> {
                log.error("Error creating route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("500", "Failed to create route: " + error.getMessage()));
            }).onErrorResume(error -> {
                log.error("Error creating route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("500", "Failed to create route: " + error.getMessage()));
            });
    }

    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<ApiResponse<RouteResponse>> getRouteById(@PathVariable Long id) {
        log.info("Getting route: {}", id);
        return apiRouteService.getRouteById(id)
            .map(ApiResponse::success)
            .onErrorResume(RouteNotFoundException.class, error -> {
                log.error("Error getting route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("404", "Route not found: " + error.getMessage()));
            }).onErrorResume(error -> {
                log.error("Error getting route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("500", "Failed to get route: " + error.getMessage()));
            });
    }

    @GetMapping(path = "/all", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public Mono<ApiResponse<List<RouteResponse>>> getAllRoutes() {
        log.info("Getting all routes");
        return apiRouteService.getAllRoutes()
            .collectList()
            .map(ApiResponse::success)
            .onErrorResume(error -> {
                log.error("Error getting all routes: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("500", "Failed to get all routes: " + error.getMessage()));
            });
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ApiResponse<RouteResponse>> updateRouteById(@PathVariable Long id,
            @RequestBody RouteRequest request) {
        log.info("Updating route: {}", id);
        return apiRouteService.updateRouteById(id, request)
            .map(ApiResponse::success)
            .onErrorResume(RouteNotFoundException.class, error -> {
                log.error("Error updating route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("404", "Route not found: " + error.getMessage()));
            }).onErrorResume(error -> {
                log.error("Error updating route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.error("500", "Failed to update route: " + error.getMessage()));
            });
    }

    @DeleteMapping("/{id}")
    public Mono<ApiResponse<Void>> deleteRouteById(@PathVariable Long id) {
        log.info("Deleting route: {}", id);
        return apiRouteService.deleteRouteById(id)
            .then(Mono.just(ApiResponse.<Void>success(null)))
            .onErrorResume(RouteDeleteException.class, error -> {
                log.error("Error deleting route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.<Void>error("500", "Failed to delete route: " + error.getMessage()));
            }).onErrorResume(error -> {
                log.error("Error deleting route: {}", error.getLocalizedMessage());
                return Mono.just(ApiResponse.<Void>error("500", "Failed to delete route: " + error.getMessage()));
            });
    }
}
