package com.api_gateway.repository;

import com.api_gateway.model.ApiRoute;
import java.time.LocalDateTime;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface ApiRouteRepository extends R2dbcRepository<ApiRoute, Long> {

    Mono<ApiRoute> findById(Long id);

    Mono<Void> deleteById(Long id);

    @Query("""
        UPDATE api_route SET
        uri = :uri,
        path = :path,
        method = :method,
        description = :description,
        group_code = :groupCode,
        status = :status,
        updated_at = :updatedAt,
        updated_by = :updatedBy
        WHERE id = :id RETURNING *
        """)
    Mono<ApiRoute> updateRoute(
        Long id,
        String uri,
        String path,
        String method,
        String description,
        String groupCode,
        String status,
        LocalDateTime updatedAt,
        String updatedBy);
}
