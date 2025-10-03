package com.miniproject.cartservice.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class ApiErrorResponse {
    private final int status;
    private final String message;
    private final Instant timestamp;
}