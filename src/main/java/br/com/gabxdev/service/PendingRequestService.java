package br.com.gabxdev.service;

import br.com.gabxdev.dto.AlteracaoLimiteResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class PendingRequestService {

    private final Map<String, DeferredResult<AlteracaoLimiteResponse>>
            pendingRequests = new ConcurrentHashMap<>();

    public DeferredResult<AlteracaoLimiteResponse> register(
            String correlationId,
            Duration timeout
    ) {

        DeferredResult<AlteracaoLimiteResponse> result =
                new DeferredResult<>(timeout.toMillis());

        pendingRequests.put(correlationId, result);

        result.onCompletion(() ->
                pendingRequests.remove(correlationId));

        result.onTimeout(() -> {
            pendingRequests.remove(correlationId);

            result.setErrorResult(
                    ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT)
                            .body(new AlteracaoLimiteResponse(408, "Tempo de espera esgotado para a efetivacao " + correlationId))
            );
        });

        return result;
    }

    public boolean complete(
            String correlationId,
            AlteracaoLimiteResponse response
    ) {

        DeferredResult<AlteracaoLimiteResponse> result =
                pendingRequests.remove(correlationId);


        return result != null &&
               result.setResult(response);
    }
}