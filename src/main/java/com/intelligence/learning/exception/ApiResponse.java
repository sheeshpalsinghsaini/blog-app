package com.intelligence.learning.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

public record ApiResponse(
        String message,
        int statusCode,
        String status
) {

    public static ApiResponse create(String name, int statusCode, String status) {
        return new ApiResponse(name,statusCode, status);
    }
}
