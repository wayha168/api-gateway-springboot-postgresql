package com.api_gateway.exception;

import groovy.transform.ToString;
import lombok.Getter;

@Getter
@ToString
public class ApiResponse<T> {

    private final boolean success;
    private final String status;
    private final String message;
    private final T data;

    public ApiResponse(boolean success, String status, String message, T data) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
            true,
            "SUCCESS",
            "Operation completed successfully",
            data);
    }

    public static <T> ApiResponse<T> error(String status, String message) {
        return new ApiResponse<>(
            false,
            status,
            message,
            null);
    }
}
