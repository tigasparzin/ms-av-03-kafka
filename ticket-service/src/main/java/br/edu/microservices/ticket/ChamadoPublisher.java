package br.edu.microservices.ticket;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
public class ChamadoPublisher {
    private static final Logger log = LoggerFactory.getLogger(ChamadoPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper mapper;
    private final String topicoTecnico;
    private final String topicoFinanceiro;
    private final long timeoutMs;

    public ChamadoPublisher(KafkaTemplate<String, String> kafka, JsonMapper mapper,
            @Value("${av03.topics.tecnico}") String topicoTecnico,
            @Value("${av03.topics.financeiro}") String topicoFinanceiro,
            @Value("${av03.kafka.publish-timeout-ms}") long timeoutMs) {
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("O prazo de publicação deve ser positivo.");
        }
        this.kafka = kafka;
        this.mapper = mapper;
        this.topicoTecnico = topicoTecnico;
        this.topicoFinanceiro = topicoFinanceiro;
        this.timeoutMs = timeoutMs;
    }

    public String publicar(ChamadoResponse chamado) {
        String topico = switch (chamado.categoria()) {
            case TECNICO -> topicoTecnico;
            case FINANCEIRO -> topicoFinanceiro;
        };
        try {
            String json = mapper.writeValueAsString(
                    new ChamadoMensagem(chamado.id(), chamado.nomeCliente(), chamado.descricao()));
            var result = kafka.send(topico, chamado.id().toString(), json).get(timeoutMs, TimeUnit.MILLISECONDS);
            log.info("Publicação confirmada: chamado={}, topico={}, particao={}, offset={}",
                    chamado.id(), topico, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            return topico;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw falha(chamado.id(), topico, exception);
        } catch (ExecutionException | TimeoutException | RuntimeException exception) {
            // A timeout does not prove absence of delivery. Do not retry the POST automatically.
            throw falha(chamado.id(), topico, exception);
        }
    }

    private PublicacaoNaoConfirmadaException falha(Long id, String topico, Exception exception) {
        log.warn("Publicação não confirmada: chamado={}, topico={}, causa={}",
                id, topico, exception.getClass().getSimpleName());
        return new PublicacaoNaoConfirmadaException(id, exception);
    }
}
