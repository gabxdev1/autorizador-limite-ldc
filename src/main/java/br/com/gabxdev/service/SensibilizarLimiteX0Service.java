package br.com.gabxdev.service;

import br.com.gabxdev.dto.AlteracaoLimiteResponse;
import br.com.gabxdev.ultis.ObterHostUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class SensibilizarLimiteX0Service {

    private final KafkaTemplate<String, String> kafkaTemplate;

    private final RedisTemplate<String, String> redisTemplate;

    private final ObterHostUtils obterHostUtils;

    private final PendingRequestService pendingRequestService;

    private final RestClient callbackClient;

    public void send(String message) {
        redisTemplate.opsForValue().set(
                message,
                obterHostUtils.obterIp(),
                Duration.ofSeconds(3)
        );

        kafkaTemplate.send("sensibilizar-limite", message);
    }

    public void sendCallback(String idEfetivacao) {
        var targetPodIp = redisTemplate.opsForValue().get(idEfetivacao);

        var myIp = obterHostUtils.obterIp();

        if (myIp.equals(targetPodIp)) {
            log.info("Request está no pod atual");

            var alteracaoLimiteResponse = new AlteracaoLimiteResponse(200, "Limite alterado com sucesso para a efetivacao " + idEfetivacao);

            pendingRequestService.complete(idEfetivacao, alteracaoLimiteResponse);

            return;
        }

        String uri = "http://" + targetPodIp + ":8080" + "/callback/" + idEfetivacao;

        log.info("URI: {}", uri);

        callbackClient.post()
                .uri(uri)
                .retrieve()
                .body(Void.class);
    }
}
