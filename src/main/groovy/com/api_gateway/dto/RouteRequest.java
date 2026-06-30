package com.api_gateway.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RouteRequest(
    String uri,
    String path,
    String method,
    String description,
    @JsonProperty("group_code") String groupCode,
    String status
) {
}
