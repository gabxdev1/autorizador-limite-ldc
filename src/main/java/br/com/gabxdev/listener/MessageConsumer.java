package br.com.gabxdev.listener;

import br.com.gabxdev.service.SensibilizarLimiteX0Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class MessageConsumer {


    private final SensibilizarLimiteX0Service sensibilizarLimiteX0Service;

    @KafkaListener(
            topics = "topico-retorno-x0",
            groupId = "autorizador-ldc")
    public void consume(String idEfetivacao,
                        Acknowledgment acknowledgment) {
        log.info("consume message: {}", idEfetivacao);

        sensibilizarLimiteX0Service.sendCallback(idEfetivacao);

        acknowledgment.acknowledge();
    }
}
