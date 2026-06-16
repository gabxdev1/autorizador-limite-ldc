package br.com.gabxdev.controller;

import br.com.gabxdev.dto.AlteracaoLimiteResponse;
import br.com.gabxdev.service.PendingRequestService;
import br.com.gabxdev.service.SensibilizarLimiteX0Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Slf4j
public class SolucaoUmController {

    private final PendingRequestService pendingRequestService;

    private final SensibilizarLimiteX0Service sensibilizarLimiteX0Service;

    @PostMapping("/alterar-limite")
    public DeferredResult<AlteracaoLimiteResponse> alterarLimite() {

        var correlationId = UUID.randomUUID().toString();

        var result = pendingRequestService.register(
                correlationId,
                Duration.ofSeconds(2)
        );

        sensibilizarLimiteX0Service.send(correlationId);

        log.info("enviando sensibilizacao de limite para a efetivacao {}", correlationId);

        return result;
    }

    @PostMapping("/callback/{idEfetivacao}")
    public ResponseEntity<Void> callback(@PathVariable String idEfetivacao) {
        var alteracaoLimiteResponse = new AlteracaoLimiteResponse(200, "Limite alterado com sucesso para a efetivacao " + idEfetivacao);

        var complete = pendingRequestService.complete(idEfetivacao, alteracaoLimiteResponse);

        if (!complete) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.accepted().build();
    }
}
