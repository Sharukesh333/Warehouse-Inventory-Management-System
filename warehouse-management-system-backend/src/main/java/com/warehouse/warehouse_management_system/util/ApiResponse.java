package com.warehouse.warehouse_management_system.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper for all REST endpoints.
 * Provides a consistent response structure across the application.
 *
 * @param <T> the type of the data payload
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /** HTTP status code of the response. */
    private int status;

    /** Human-readable message accompanying the response. */
    private String message;

    /** The actual response payload; null for error or no-content responses. */
    private T data;

    /** Timestamp when the response was generated. */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /** Indicates whether the request was processed successfully. */
    private boolean success;

    // -------------------------------------------------------------------------
    // Static factory helpers
    // -------------------------------------------------------------------------

    /**
     * Creates a successful {@code 200 OK} response with a data payload.
     *
     * @param message human-readable message
     * @param data    response payload
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> success(String message, T data) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Creates a successful {@code 201 Created} response with a data payload.
     *
     * @param message human-readable message
     * @param data    response payload
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(HttpStatus.CREATED.value())
                .message(message)
                .data(data)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Creates a successful {@code 204 No Content} response (no payload).
     *
     * @param message human-readable message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> noContent(String message) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(HttpStatus.NO_CONTENT.value())
                .message(message)
                .success(true)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }

    /**
     * Creates an error response with a configurable HTTP status.
     *
     * @param status  HTTP status code
     * @param message error message
     * @param <T>     payload type (typically {@code Void})
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> error(HttpStatus status, String message) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(status.value())
                .message(message)
                .success(false)
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(status).body(response);
    }

    /**
     * Creates a {@code 400 Bad Request} error response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
        return error(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Creates a {@code 401 Unauthorized} error response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
        return error(HttpStatus.UNAUTHORIZED, message);
    }

    /**
     * Creates a {@code 403 Forbidden} error response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        return error(HttpStatus.FORBIDDEN, message);
    }

    /**
     * Creates a {@code 404 Not Found} error response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        return error(HttpStatus.NOT_FOUND, message);
    }

    /**
     * Creates a {@code 409 Conflict} error response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> conflict(String message) {
        return error(HttpStatus.CONFLICT, message);
    }

    /**
     * Creates a {@code 500 Internal Server Error} response.
     *
     * @param message error message
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> internalError(String message) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    /**
     * Creates a successful response with a custom HTTP status.
     *
     * @param status  HTTP status
     * @param message human-readable message
     * @param data    response payload
     * @param <T>     payload type
     * @return wrapped {@link ResponseEntity}
     */
    public static <T> ResponseEntity<ApiResponse<T>> of(HttpStatus status, String message, T data) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .status(status.value())
                .message(message)
                .data(data)
                .success(status.is2xxSuccessful())
                .timestamp(LocalDateTime.now())
                .build();
        return ResponseEntity.status(status).body(response);
    }
}
