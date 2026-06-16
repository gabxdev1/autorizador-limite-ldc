package br.com.gabxdev.model;

import org.springframework.web.context.request.async.DeferredResult;

import java.time.Instant;

public record PendingRequest<T>(
        String correlationId,
        DeferredResult<T> deferredResult,
        Instant createdAt
) {
}
